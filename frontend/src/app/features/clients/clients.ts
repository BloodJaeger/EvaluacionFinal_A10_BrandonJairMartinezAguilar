import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { Client, ClientRequest } from '../../core/models/client.model';
import { ClientService } from '../../core/services/client.service';
import { NotificationService } from '../../core/services/notification.service';
import { formatDate } from '../../core/utils/format.util';
import { extractErrorMessage } from '../../core/utils/http-error.util';

/**
 * Gestión de clientes: listado con búsqueda por nombre y alta/edición/baja.
 * La baja devuelve 409 si el cliente ya tiene rentas registradas (el backend
 * lo informa y se muestra el mensaje de error).
 */
@Component({
  selector: 'app-clients',
  imports: [ReactiveFormsModule],
  templateUrl: './clients.html',
  styleUrl: './clients.css',
})
export class Clients implements OnInit {
  private readonly formBuilder = inject(FormBuilder);
  private readonly clientService = inject(ClientService);
  private readonly notifications = inject(NotificationService);

  protected readonly clients = signal<Client[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly saving = signal(false);
  protected readonly showForm = signal(false);
  protected readonly editing = signal<Client | null>(null);
  protected readonly searchTerm = signal('');

  protected readonly formatDate = formatDate;

  protected readonly form = this.formBuilder.nonNullable.group({
    fullName: ['', [Validators.required, Validators.maxLength(120)]],
    address: ['', [Validators.required, Validators.maxLength(200)]],
    birthDate: ['', [Validators.required]],
    phone: ['', [Validators.required, Validators.pattern(/^[0-9+\- ]{7,20}$/)]],
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.error.set(null);
    this.clientService.findAll(this.searchTerm()).subscribe({
      next: (clients) => {
        this.clients.set(clients);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.error.set(extractErrorMessage(error));
        this.loading.set(false);
      },
    });
  }

  protected onSearchInput(event: Event): void {
    this.searchTerm.set((event.target as HTMLInputElement).value);
  }

  protected search(event: Event): void {
    event.preventDefault();
    this.load();
  }

  protected clearSearch(): void {
    this.searchTerm.set('');
    this.load();
  }

  protected openCreate(): void {
    this.editing.set(null);
    this.form.reset({ fullName: '', address: '', birthDate: '', phone: '' });
    this.showForm.set(true);
  }

  protected openEdit(client: Client): void {
    this.editing.set(client);
    this.form.reset({
      fullName: client.fullName,
      address: client.address,
      birthDate: client.birthDate,
      phone: client.phone,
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
    const request: ClientRequest = this.form.getRawValue();
    const current = this.editing();
    this.saving.set(true);
    const operation$ = current
      ? this.clientService.update(current.id, request)
      : this.clientService.create(request);
    operation$.subscribe({
      next: (saved) => {
        this.saving.set(false);
        this.showForm.set(false);
        this.editing.set(null);
        this.notifications.success(
          current ? `Cliente ${saved.fullName} actualizado.` : `Cliente ${saved.fullName} registrado.`,
        );
        this.load();
      },
      error: (error: unknown) => {
        this.saving.set(false);
        this.notifications.error(extractErrorMessage(error));
      },
    });
  }

  protected delete(client: Client): void {
    const confirmed = window.confirm(
      `¿Eliminar al cliente ${client.fullName}? Esta acción no se puede deshacer.`,
    );
    if (!confirmed) {
      return;
    }
    this.clientService.delete(client.id).subscribe({
      next: () => {
        this.notifications.success('Cliente eliminado.');
        this.load();
      },
      error: (error: unknown) => this.notifications.error(extractErrorMessage(error)),
    });
  }
}
