import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../services/api.service';
import { AuthService } from '../services/auth.service';
import { Trail } from '../models';

@Component({
  selector: 'app-create-hike',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="card" style="max-width: 600px; margin: 1rem auto;">
      <h2>Créer une randonnée</h2>
      <form (ngSubmit)="submit()">
        <div class="field"><label>Titre</label><input [(ngModel)]="form.title" name="title" required /></div>
        <div class="field"><label>Description</label><textarea [(ngModel)]="form.description" name="desc" rows="3" required></textarea></div>
        <div class="field">
          <label>Sentier</label>
          <select [(ngModel)]="form.trailId" name="trail" required>
            <option value="">-- choisir --</option>
            @for (t of trails(); track t.id) {
              <option [value]="t.id">{{ t.name }} ({{ t.difficulty }} · {{ t.lengthKm }}km)</option>
            }
          </select>
        </div>
        <div class="row">
          <div class="field"><label>Date/heure départ</label><input type="datetime-local" [(ngModel)]="form.startDateTime" name="start" required /></div>
          <div class="field"><label>Durée (min)</label><input type="number" [(ngModel)]="form.expectedDurationMinutes" name="dur" required /></div>
        </div>
        <div class="row">
          <div class="field"><label>Date limite inscription</label><input type="datetime-local" [(ngModel)]="form.registrationDeadline" name="dl" required /></div>
          <div class="field"><label>Capacité</label><input type="number" [(ngModel)]="form.capacity" name="cap" required /></div>
        </div>
        <button class="primary" type="submit" [disabled]="loading()">Créer</button>
        @if (error()) { <p class="error">{{ error() }}</p> }
      </form>
    </div>
  `,
})
export class CreateHikeComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  trails = signal<Trail[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);

  form = {
    title: '',
    description: '',
    trailId: '',
    startDateTime: '',
    expectedDurationMinutes: 180,
    registrationDeadline: '',
    capacity: 10,
  };

  ngOnInit(): void {
    this.api.listTrails().subscribe((ts) => this.trails.set(ts));
  }

  submit(): void {
    const s = this.auth.session();
    if (!s?.hikerId) { this.error.set('Session invalide'); return; }
    this.loading.set(true);
    this.error.set(null);
    const body = {
      organizerId: s.hikerId,
      title: this.form.title,
      description: this.form.description,
      trailId: this.form.trailId,
      startDateTime: new Date(this.form.startDateTime).toISOString(),
      expectedDurationMinutes: Number(this.form.expectedDurationMinutes),
      registrationDeadline: new Date(this.form.registrationDeadline).toISOString(),
      capacity: Number(this.form.capacity),
    };
    this.api.createHike(body).subscribe({
      next: () => this.router.navigate(['/hikes']),
      error: (e) => { this.loading.set(false); this.error.set(e?.error?.message ?? 'Erreur'); },
    });
  }
}
