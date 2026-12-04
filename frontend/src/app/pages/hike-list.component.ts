import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../services/api.service';
import { AuthService } from '../services/auth.service';
import { Hike } from '../models';

@Component({
  selector: 'app-hike-list',
  standalone: true,
  imports: [FormsModule, RouterLink],
  template: `
    <h2>Randonnées</h2>
    <div class="card">
      <div class="row">
        <div class="field"><label>Nom du sentier</label><input [(ngModel)]="trailName" name="trail" /></div>
        <div class="field"><label>Date</label><input type="date" [(ngModel)]="date" name="date" /></div>
        <div class="field">
          <label>Difficulté</label>
          <select [(ngModel)]="difficulty" name="diff">
            <option value="">Toutes</option>
            <option value="FACILE">Facile</option>
            <option value="INTERMEDIAIRE">Intermédiaire</option>
            <option value="DIFFICILE">Difficile</option>
          </select>
        </div>
        @if (session()?.hikerId) {
          <div class="field">
            <label><input type="checkbox" [(ngModel)]="onlyMine" name="mine" style="width:auto; margin-right:0.4rem" />Mes randonnées</label>
          </div>
        }
        <div class="field"><button class="primary" (click)="search()">Rechercher</button></div>
      </div>
    </div>

    @if (loading()) { <p>Chargement...</p> }
    @if (error()) { <p class="error">{{ error() }}</p> }
    @if (!loading() && hikes().length === 0) { <p class="muted">Aucune randonnée trouvée.</p> }

    @for (h of hikes(); track h.id) {
      <div class="card">
        <div style="display:flex; justify-content:space-between; align-items:start; gap:1rem;">
          <div>
            <h3 style="margin:0 0 0.3rem"><a [routerLink]="['/hikes', h.id]">{{ h.title }}</a></h3>
            <p class="muted">{{ h.trailName }} · {{ h.startDateTime | date:'short' }} · {{ h.confirmedCount }}/{{ h.capacity }} confirmés</p>
            <p>{{ h.description }}</p>
          </div>
          <span class="badge" [class]="'badge ' + h.status">{{ h.status }}</span>
        </div>
      </div>
    }
  `,
})
export class HikeListComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);
  readonly session = this.auth.session;

  trailName = '';
  date = '';
  difficulty = '';
  onlyMine = false;

  hikes = signal<Hike[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);

  ngOnInit(): void {
    this.search();
  }

  search(): void {
    this.loading.set(true);
    this.error.set(null);
    const params: { trailName?: string; date?: string; difficulty?: string; hikerId?: string } = {};
    if (this.trailName) params.trailName = this.trailName;
    if (this.date) params.date = this.date;
    if (this.difficulty) params.difficulty = this.difficulty;
    if (this.onlyMine && this.session()?.hikerId) params.hikerId = this.session()!.hikerId!;
    this.api.listHikes(params).subscribe({
      next: (hs) => { this.hikes.set(hs); this.loading.set(false); },
      error: (e) => { this.loading.set(false); this.error.set(e?.error?.message ?? 'Erreur'); },
    });
  }
}
