import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { DatePipe } from '@angular/common';
import { ApiService } from '../services/api.service';
import { AuthService } from '../services/auth.service';
import { Hike } from '../models';

@Component({
  selector: 'app-hike-detail',
  standalone: true,
  imports: [FormsModule, DatePipe],
  template: `
    @if (hike(); as h) {
      <div class="card">
        <div style="display:flex; justify-content:space-between; align-items:start; gap:1rem;">
          <div>
            <h2 style="margin:0">{{ h.title }}</h2>
            <p class="muted">{{ h.trailName }}</p>
          </div>
          <span class="badge" [class]="'badge ' + h.status">{{ h.status }}</span>
        </div>
        <p>{{ h.description }}</p>
        <p><strong>Départ:</strong> {{ h.startDateTime | date:'full' }}</p>
        <p><strong>Date limite d'inscription:</strong> {{ h.registrationDeadline | date:'medium' }}</p>
        <p><strong>Places:</strong> {{ h.confirmedCount }}/{{ h.capacity }} confirmés · {{ h.waitingCount }} en attente</p>
        @if (h.cancellationReason) { <p class="error">Annulée: {{ h.cancellationReason }}</p> }

        <div style="display:flex; gap:0.5rem; margin-top:1rem; flex-wrap:wrap;">
          @if (canSignup()) {
            <button class="primary" (click)="signUp()" [disabled]="busy()">S'inscrire</button>
          }
          @if (myRegistration(); as reg) {
            <button class="danger" (click)="cancelSignUp(reg.id)" [disabled]="busy()">Annuler mon inscription</button>
          }
          @if (canManage() && h.status === 'OUVERTE' || canManage() && h.status === 'COMPLETE') {
            <button class="danger" (click)="cancelHike()" [disabled]="busy()">Annuler la randonnée</button>
          }
          @if (canManage() && h.status !== 'ANNULEE' && h.status !== 'FERMEE' && h.status !== 'TERMINEE') {
            <button (click)="closeHike()" [disabled]="busy()">Fermer les inscriptions</button>
          }
        </div>
        @if (message()) { <p class="success">{{ message() }}</p> }
        @if (error()) { <p class="error">{{ error() }}</p> }
      </div>

      <div class="card">
        <h3>Inscriptions</h3>
        @if (h.registrations.length === 0) {
          <p class="muted">Aucune inscription.</p>
        } @else {
          <table>
            <thead><tr><th>Randonneur</th><th>Statut</th><th>Position</th><th>Date</th></tr></thead>
            <tbody>
              @for (r of h.registrations; track r.id) {
                <tr>
                  <td>{{ r.hikerId }}</td>
                  <td>{{ r.status }}</td>
                  <td>{{ r.waitlistPosition ?? '-' }}</td>
                  <td>{{ r.signUpDate | date:'short' }}</td>
                </tr>
              }
            </tbody>
          </table>
        }
      </div>
    } @else {
      <p>Chargement...</p>
    }
  `,
})
export class HikeDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);

  hike = signal<Hike | null>(null);
  busy = signal(false);
  message = signal<string | null>(null);
  error = signal<string | null>(null);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    const id = this.route.snapshot.paramMap.get('id')!;
    this.api.getHike(id).subscribe({
      next: (h) => this.hike.set(h),
      error: (e) => this.error.set(e?.error?.message ?? 'Erreur'),
    });
  }

  canSignup(): boolean {
    const h = this.hike();
    const s = this.auth.session();
    if (!h || !s?.hikerId) return false;
    if (h.status !== 'OUVERTE' && h.status !== 'COMPLETE') return false;
    return !h.registrations.some((r) => r.hikerId === s.hikerId && r.status !== 'ANNULEE');
  }

  myRegistration() {
    const h = this.hike();
    const s = this.auth.session();
    if (!h || !s?.hikerId) return null;
    return h.registrations.find((r) => r.hikerId === s.hikerId && r.status !== 'ANNULEE') ?? null;
  }

  canManage(): boolean {
    const s = this.auth.session();
    if (!s) return false;
    return s.role === 'ADMIN' || s.role === 'ORGANIZER';
  }

  signUp(): void {
    const h = this.hike();
    const s = this.auth.session();
    if (!h || !s?.hikerId) return;
    this.busy.set(true);
    this.message.set(null);
    this.error.set(null);
    this.api.signUp(h.id, s.hikerId).subscribe({
      next: () => { this.busy.set(false); this.message.set('Inscription enregistrée.'); this.load(); },
      error: (e) => { this.busy.set(false); this.error.set(e?.error?.message ?? 'Erreur'); },
    });
  }

  cancelSignUp(registrationId: string): void {
    const h = this.hike();
    const s = this.auth.session();
    if (!h || !s?.hikerId) return;
    this.busy.set(true);
    this.api.cancelSignUp(h.id, registrationId, s.hikerId).subscribe({
      next: () => { this.busy.set(false); this.message.set('Inscription annulée.'); this.load(); },
      error: (e) => { this.busy.set(false); this.error.set(e?.error?.message ?? 'Erreur'); },
    });
  }

  cancelHike(): void {
    const h = this.hike();
    const s = this.auth.session();
    if (!h || !s) return;
    const reason = prompt('Raison de l\'annulation?');
    if (!reason) return;
    this.busy.set(true);
    this.api.cancelHike(h.id, reason, s.hikerId ?? h.organizerId).subscribe({
      next: () => { this.busy.set(false); this.message.set('Randonnée annulée.'); this.load(); },
      error: (e) => { this.busy.set(false); this.error.set(e?.error?.message ?? 'Erreur'); },
    });
  }

  closeHike(): void {
    const h = this.hike();
    if (!h) return;
    this.busy.set(true);
    this.api.closeHike(h.id).subscribe({
      next: () => { this.busy.set(false); this.message.set('Inscriptions fermées.'); this.load(); },
      error: (e) => { this.busy.set(false); this.error.set(e?.error?.message ?? 'Erreur'); },
    });
  }
}
