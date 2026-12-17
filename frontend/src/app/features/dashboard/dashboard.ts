import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { Rental } from '../../core/models/rental.model';
import { Vehicle } from '../../core/models/vehicle.model';
import { ReportService } from '../../core/services/report.service';
import { formatAmount, formatDate } from '../../core/utils/format.util';
import { extractErrorMessage } from '../../core/utils/http-error.util';

/**
 * Panel general: contadores y listas rápidas (rentas activas y vehículos disponibles).
 * Se alimenta de los endpoints de reportes (solo consulta).
 */
@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard implements OnInit {
  private readonly reports = inject(ReportService);

  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly activeRentals = signal<Rental[]>([]);
  protected readonly availableVehicles = signal<Vehicle[]>([]);
  protected readonly totalRentals = signal(0);

  protected readonly formatDate = formatDate;
  protected readonly formatAmount = formatAmount;

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    forkJoin({
      active: this.reports.activeRentals(),
      available: this.reports.availableVehicles(),
      all: this.reports.rentals(),
    }).subscribe({
      next: ({ active, available, all }) => {
        this.activeRentals.set(active);
        this.availableVehicles.set(available);
        this.totalRentals.set(all.length);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(extractErrorMessage(error));
        this.loading.set(false);
      },
    });
  }
}
