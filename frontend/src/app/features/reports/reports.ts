import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';

import { Rental, RentalReportFilters } from '../../core/models/rental.model';
import { Vehicle } from '../../core/models/vehicle.model';
import { NotificationService } from '../../core/services/notification.service';
import { ReportService } from '../../core/services/report.service';
import { formatAmount, formatDate } from '../../core/utils/format.util';
import { extractErrorMessage } from '../../core/utils/http-error.util';

type ReportTab = 'rentals' | 'active' | 'available';

/**
 * Reportes simples (solo consulta):
 * - Rentas realizadas, con filtros opcionales por estado y rango de fechas.
 * - Rentas activas.
 * - Vehículos disponibles.
 */
@Component({
  selector: 'app-reports',
  imports: [ReactiveFormsModule],
  templateUrl: './reports.html',
  styleUrl: './reports.css',
})
export class Reports implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly reportService = inject(ReportService);
  private readonly notifications = inject(NotificationService);

  protected readonly activeTab = signal<ReportTab>('rentals');
  protected readonly rentals = signal<Rental[]>([]);
  protected readonly activeRentals = signal<Rental[]>([]);
  protected readonly availableVehicles = signal<Vehicle[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly formatDate = formatDate;
  protected readonly formatAmount = formatAmount;

  protected readonly filterForm = this.formBuilder.nonNullable.group({
    status: [''],
    from: [''],
    to: [''],
  });

  /** Suma de los totales de las rentas mostradas (solo las finalizadas tienen total). */
  protected readonly totalIncome = computed(() =>
    this.rentals().reduce((sum, rental) => sum + (rental.totalAmount ?? 0), 0),
  );

  ngOnInit(): void {
    this.loadRentals();
    this.loadActiveRentals();
    this.loadAvailableVehicles();
  }

  protected selectTab(tab: ReportTab): void {
    this.activeTab.set(tab);
  }

  protected reloadCurrent(): void {
    const tab = this.activeTab();
    if (tab === 'rentals') {
      this.loadRentals();
    } else if (tab === 'active') {
      this.loadActiveRentals();
    } else {
      this.loadAvailableVehicles();
    }
  }

  protected loadRentals(event?: Event): void {
    event?.preventDefault();
    const filters = this.filterForm.getRawValue();
    const request: RentalReportFilters = {
      status: filters.status as RentalReportFilters['status'],
      from: filters.from || undefined,
      to: filters.to || undefined,
    };
    this.loading.set(true);
    this.error.set(null);
    this.reportService.rentals(request).subscribe({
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

  protected loadActiveRentals(): void {
    this.loading.set(true);
    this.reportService.activeRentals().subscribe({
      next: (rentals) => {
        this.activeRentals.set(rentals);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loading.set(false);
        this.notifications.error(extractErrorMessage(error));
      },
    });
  }

  protected loadAvailableVehicles(): void {
    this.loading.set(true);
    this.reportService.availableVehicles().subscribe({
      next: (vehicles) => {
        this.availableVehicles.set(vehicles);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loading.set(false);
        this.notifications.error(extractErrorMessage(error));
      },
    });
  }
}
