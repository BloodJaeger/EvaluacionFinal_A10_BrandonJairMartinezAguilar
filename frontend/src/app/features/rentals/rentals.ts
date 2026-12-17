import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { Client } from '../../core/models/client.model';
import { Rental, RentalStatus } from '../../core/models/rental.model';
import { Vehicle } from '../../core/models/vehicle.model';
import { ClientService } from '../../core/services/client.service';
import { NotificationService } from '../../core/services/notification.service';
import { RentalService } from '../../core/services/rental.service';
import { VehicleService } from '../../core/services/vehicle.service';
import { addDaysIso, formatAmount, formatDate, todayIso } from '../../core/utils/format.util';
import { extractErrorMessage } from '../../core/utils/http-error.util';

/**
 * Flujo crítico del sistema: registrar rentas y devoluciones.
 *
 * Reglas que aplica el backend y que esta pantalla refleja:
 * - RN-01 / RN-06: solo se ofrecen vehículos DISPONIBLE.
 * - RN-02: al crear la renta el vehículo pasa a RENTADO.
 * - RN-09: total = días (mínimo 1) x tarifa congelada al rentar.
 * - RN-05: al devolver, el vehículo vuelve a DISPONIBLE o pasa a MANTENIMIENTO
 *          si se reporta una falla.
 */
@Component({
  selector: 'app-rentals',
  imports: [ReactiveFormsModule],
  templateUrl: './rentals.html',
  styleUrl: './rentals.css',
})
export class Rentals implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly rentalService = inject(RentalService);
  private readonly clientService = inject(ClientService);
  private readonly vehicleService = inject(VehicleService);
  private readonly notifications = inject(NotificationService);

  protected readonly rentals = signal<Rental[]>([]);
  protected readonly clients = signal<Client[]>([]);
  protected readonly availableVehicles = signal<Vehicle[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly statusFilter = signal<RentalStatus | ''>('');
  protected readonly showRentalForm = signal(false);
  protected readonly returningRental = signal<Rental | null>(null);

  protected readonly formatDate = formatDate;
  protected readonly formatAmount = formatAmount;

  /** Fecha de hoy (YYYY-MM-DD) para el atributo min de los campos de fecha. */
  protected readonly today = todayIso();

  /** Formulario de nueva renta: el empleado se toma del token en el backend. */
  protected readonly rentalForm = this.formBuilder.nonNullable.group({
    clientId: [0, [Validators.required, Validators.min(1)]],
    vehicleId: [0, [Validators.required, Validators.min(1)]],
    startDate: ['', [Validators.required]],
    estimatedEndDate: ['', [Validators.required]],
  });

  /** Formulario de devolución. */
  protected readonly returnForm = this.formBuilder.nonNullable.group({
    actualEndDate: ['', [Validators.required]],
    reportedFault: [false],
    returnNotes: ['', [Validators.maxLength(300)]],
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.rentalService.findAll(this.statusFilter()).subscribe({
      next: (rentals) => {
        this.rentals.set(rentals);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(extractErrorMessage(error));
        this.loading.set(false);
      },
    });
  }

  protected onFilterChange(event: Event): void {
    const value = (event.target as HTMLSelectElement).value as RentalStatus | '';
    this.statusFilter.set(value);
    this.load();
  }

  protected openRentalForm(): void {
    const today = todayIso();
    this.rentalForm.reset({
      clientId: 0,
      vehicleId: 0,
      startDate: today,
      estimatedEndDate: addDaysIso(today, 1),
    });
    this.returningRental.set(null);
    this.showRentalForm.set(true);
    this.loadFormData();
  }

  protected cancelRentalForm(): void {
    this.showRentalForm.set(false);
  }

  protected createRental(): void {
    if (this.rentalForm.invalid) {
      this.rentalForm.markAllAsTouched();
      return;
    }
    const raw = this.rentalForm.getRawValue();
    // RN-03: la renta no puede iniciar en el pasado y el fin estimado debe ser posterior
    if (raw.startDate < todayIso()) {
      this.notifications.error('La fecha de inicio no puede ser anterior a hoy.');
      return;
    }
    if (raw.estimatedEndDate <= raw.startDate) {
      this.notifications.error(
        'La fecha de fin estimada debe ser posterior a la fecha de inicio.',
      );
      return;
    }
    this.saving.set(true);
    this.rentalService
      .create({
        clientId: Number(raw.clientId),
        vehicleId: Number(raw.vehicleId),
        startDate: raw.startDate,
        estimatedEndDate: raw.estimatedEndDate,
      })
      .subscribe({
        next: (rental) => {
          this.saving.set(false);
          this.showRentalForm.set(false);
          this.notifications.success(
            `Renta #${rental.id} registrada. El vehículo ${rental.vehicle.plate} pasó a estado RENTADO.`,
          );
          this.load();
        },
        error: (error: unknown) => {
          this.saving.set(false);
          this.notifications.error(extractErrorMessage(error));
        },
      });
  }

  private loadFormData(): void {
    this.clientService.findAll().subscribe({
      next: (clients) => this.clients.set(clients),
      error: (error: unknown) => this.notifications.error(extractErrorMessage(error)),
    });
    this.vehicleService.findAll({ status: 'DISPONIBLE' }).subscribe({
      next: (vehicles) => this.availableVehicles.set(vehicles),
      error: (error: unknown) => this.notifications.error(extractErrorMessage(error)),
    });
  }

  /** Abre el panel de devolución para una renta ACTIVA. */
  protected openReturnForm(rental: Rental): void {
    this.returnForm.reset({
      actualEndDate: todayIso(),
      reportedFault: false,
      returnNotes: '',
    });
    this.showRentalForm.set(false);
    this.returningRental.set(rental);
  }

  protected cancelReturnForm(): void {
    this.returningRental.set(null);
  }

  /**
   * Vista previa del total a pagar (misma regla RN-09 del backend):
   * días transcurridos con mínimo 1, multiplicados por la tarifa congelada.
   */
  protected returnPreview(): string {
    const rental = this.returningRental();
    if (!rental) {
      return '';
    }
    const actualEndDate = this.returnForm.controls.actualEndDate.value;
    if (!actualEndDate) {
      return '';
    }
    const start = new Date(`${rental.startDate}T00:00:00`);
    const end = new Date(`${actualEndDate}T00:00:00`);
    if (Number.isNaN(end.getTime()) || end.getTime() < start.getTime()) {
      return '';
    }
    const days = Math.max(Math.round((end.getTime() - start.getTime()) / 86_400_000), 1);
    return `${days} día(s) × ${formatAmount(rental.dailyRate)} = ${formatAmount(days * rental.dailyRate)}`;
  }

  protected confirmReturn(): void {
    const rental = this.returningRental();
    if (!rental) {
      return;
    }
    if (this.returnForm.invalid) {
      this.returnForm.markAllAsTouched();
      return;
    }
    const raw = this.returnForm.getRawValue();
    const notes = raw.returnNotes.trim();
    this.saving.set(true);
    this.rentalService
      .returnVehicle(rental.id, {
        actualEndDate: raw.actualEndDate,
        reportedFault: raw.reportedFault,
        returnNotes: notes.length > 0 ? notes : null,
      })
      .subscribe({
        next: (closed) => {
          this.saving.set(false);
          this.returningRental.set(null);
          const nextStatus =
            closed.vehicle.status === 'MANTENIMIENTO'
              ? 'MANTENIMIENTO (falla reportada)'
              : 'DISPONIBLE';
          this.notifications.success(
            `Devolución registrada. Total: ${formatAmount(closed.totalAmount)}. Vehículo ${closed.vehicle.plate}: ${nextStatus}.`,
          );
          this.load();
        },
        error: (error: unknown) => {
          this.saving.set(false);
          this.notifications.error(extractErrorMessage(error));
        },
      });
  }

  protected statusLabel(status: RentalStatus): string {
    return status === 'ACTIVA' ? 'Activa' : 'Finalizada';
  }
}
