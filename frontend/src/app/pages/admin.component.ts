import { Component, inject, signal } from '@angular/core';
import { ApiService } from '../services/api.service';

@Component({
  selector: 'app-admin',
  standalone: true,
  template: `
    <div class="card" style="max-width: 600px; margin: 1rem auto;">
      <h2>Déclencheurs du planificateur</h2>
      <p class="muted">Lance manuellement les tâches planifiées (utile pour la démo).</p>
      <div style="display:flex; gap:0.5rem;">
        <button class="primary" (click)="closeHikes()" [disabled]="busy()">Fermer les inscriptions arrivées à échéance</button>
        <button class="primary" (click)="sendReminders()" [disabled]="busy()">Envoyer les rappels (J-1)</button>
      </div>
      @if (message()) { <p class="success">{{ message() }}</p> }
      @if (error()) { <p class="error">{{ error() }}</p> }
    </div>
  `,
})
export class AdminComponent {
  private readonly api = inject(ApiService);
  busy = signal(false);
  message = signal<string | null>(null);
  error = signal<string | null>(null);

  closeHikes(): void {
    this.busy.set(true);
    this.api.triggerCloseHikes().subscribe({
      next: () => { this.busy.set(false); this.message.set('Tâche close-hikes exécutée.'); },
      error: (e) => { this.busy.set(false); this.error.set(e?.error?.message ?? 'Erreur'); },
    });
  }

  sendReminders(): void {
    this.busy.set(true);
    this.api.triggerSendReminders().subscribe({
      next: () => { this.busy.set(false); this.message.set('Rappels envoyés.'); },
      error: (e) => { this.busy.set(false); this.error.set(e?.error?.message ?? 'Erreur'); },
    });
  }
}
