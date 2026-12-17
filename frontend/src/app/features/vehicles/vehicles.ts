import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import {
  Vehicle,
  VehicleCategory,
  VehicleRequest,
  VehicleStatus,
} from '../../core/models/vehicle.model';
import { NotificationService } from '../../core/services/notification.service';
import { VehicleCategoryService } from '../../core/services/vehicle-category.service';
import { VehicleService } from '../../core/services/vehicle.service';
import { formatAmount } from '../../core/utils/format.util';
import { extractErrorMessage } from '../../core/utils/http-error.util';

/**
 * Gestión de vehículos: listado con filtros, alta/edición/baja y cambio manual
 * de estado (DISPONIBLE <-> MANTENIMIENTO).
 * El estado RENTADO nunca se asigna desde aquí: solo lo pone el registro de una
 * renta (RN-02) y el backend rechaza ese cambio manual con 409 (RN-08).
 */
@Component({
  selector: 'app-vehicles',
  imports: [ReactiveFormsModule],
  templateUrl: './vehicles.html',
  styleUrl: './vehicles.css',
})
export class Vehicles implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly vehicleService = inject(VehicleService);
  private readonly categoryService = inject(VehicleCategoryService);
  private readonly notifications = inject(NotificationService);

  protected readonly vehicles = signal<Vehicle[]>([]);
  protected readonly categories = signal<VehicleCategory[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly showForm = signal(false);
  protected readonly editing = signal<Vehicle | null>(null);

  protected readonly formatAmount = formatAmount;

  /** Filtros del listado: GET /api/vehicles?status=&categoryId=. */
  protected readonly filterForm = this.formBuilder.nonNullable.group({
    status: [''],
    categoryId: [''],
  });

  /** Formulario de alta/edición (el estado no se define aquí). */
  protected readonly form = this.formBuilder.nonNullable.group({
    plate: ['', [Validators.required, Validators.pattern(/^[A-Za-z]{3}-?[0-9]{3,4}$/)]],
    model: ['', [Validators.required, Validators.maxLength(80)]],
    characteristics: ['', [Validators.maxLength(300)]],
    dailyRate: [0, [Validators.required, Validators.min(0.01)]],
    categoryId: [0, [Validators.required, Validators.min(1)]],
  });

  ngOnInit(): void {
    this.loadCategories();
    this.load();
  }

  protected load(): void {
    const filters = this.filterForm.getRawValue();
    this.loading.set(true);
    this.error.set(null);
    this.vehicleService
      .findAll({
        status: filters.status as VehicleStatus | '',
        categoryId: filters.categoryId ? Number(filters.categoryId) : '',
      })
      .subscribe({
        next: (vehicles) => {
          this.vehicles.set(vehicles);
          this.loading.set(false);
        },
        error: (error: unknown) => {
          this.error.set(extractErrorMessage(error));
          this.loading.set(false);
        },
      });
  }

  protected applyFilters(event: Event): void {
    event.preventDefault();
    this.load();
  }

  protected openCreate(): void {
    this.editing.set(null);
    const firstCategoryId = this.categories().length > 0 ? this.categories()[0].id : 0;
    this.form.reset({
      plate: '',
      model: '',
      characteristics: '',
      dailyRate: 0,
      categoryId: firstCategoryId,
    });
    this.showForm.set(true);
  }

  protected openEdit(vehicle: Vehicle): void {
    this.editing.set(vehicle);
    this.form.reset({
      plate: vehicle.plate,
      model: vehicle.model,
      characteristics: vehicle.characteristics ?? '',
      dailyRate: vehicle.dailyRate,
      categoryId: vehicle.category.id,
    });
    this.showForm.set(true);
  }

  protected cancelForm(): void {
    this.showForm.set(false);
    this.editing.set(null);
  }

  protected save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const raw = this.form.getRawValue();
    const characteristics = raw.characteristics.trim();
    const request: VehicleRequest = {
      plate: raw.plate.trim().toUpperCase(),
      model: raw.model.trim(),
      characteristics: characteristics.length > 0 ? characteristics : null,
      dailyRate: Number(raw.dailyRate),
      categoryId: Number(raw.categoryId),
    };
    const current = this.editing();
    this.saving.set(true);
    const operation$ = current
      ? this.vehicleService.update(current.id, request)
      : this.vehicleService.create(request);
    operation$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.showForm.set(false);
        this.editing.set(null);
        this.notifications.success(
          current ? `Vehículo ${saved.plate} actualizado.` : `Vehículo ${saved.plate} registrado.`,
        );
        this.load();
      },
      error: (error: unknown) => {
        this.saving.set(false);
        this.notifications.error(extractErrorMessage(error));
      },
    });
  }

  /** Cambio manual de estado: DISPONIBLE -> MANTENIMIENTO o MANTENIMIENTO -> DISPONIBLE. */
  protected changeStatus(vehicle: Vehicle, status: VehicleStatus): void {
    const question =
      status === 'MANTENIMIENTO'
        ? `¿Enviar el vehículo ${vehicle.plate} a mantenimiento? Dejará de estar disponible para renta.`
        : `¿Marcar el vehículo ${vehicle.plate} como disponible?`;
    if (!window.confirm(question)) {
      return;
    }
    this.vehicleService.updateStatus(vehicle.id, status).subscribe({
      next: (updated) => {
        this.notifications.success(
          `Vehículo ${updated.plate}: estado ${this.statusLabel(updated.status)}.`,
        );
        this.load();
      },
      error: (error: unknown) => this.notifications.error(extractErrorMessage(error)),
    });
  }

  protected delete(vehicle: Vehicle): void {
    const confirmed = window.confirm(
      `¿Eliminar el vehículo ${vehicle.plate}? Esta acción no se puede deshacer.`,
    );
    if (!confirmed) {
      return;
    }
    this.vehicleService.delete(vehicle.id).subscribe({
      next: () => {
        this.notifications.success('Vehículo eliminado.');
        this.load();
      },
      error: (error: unknown) => this.notifications.error(extractErrorMessage(error)),
    });
  }

  protected statusLabel(status: VehicleStatus): string {
    switch (status) {
      case 'DISPONIBLE':
        return 'Disponible';
      case 'RENTADO':
        return 'Rentado';
      case 'MANTENIMIENTO':
        return 'Mantenimiento';
    }
  }

  private loadCategories(): void {
    this.categoryService.findAll().subscribe({
      next: (categories) => this.categories.set(categories),
      error: (error: unknown) => this.notifications.error(extractErrorMessage(error)),
    });
  }
}
