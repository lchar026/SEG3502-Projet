import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../services/api.service';
import { AuthService } from '../services/auth.service';
import { Hiker } from '../models';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [FormsModule],
  template: `
    @if (hiker(); as h) {
      <div class="card" style="max-width: 600px; margin: 1rem auto;">
        <h2>Mon profil</h2>
        <p class="muted">{{ h.firstName }} {{ h.lastName }} · {{ h.email }}</p>
        <p>Statut: <strong>{{ h.membershipStatus }}</strong> · Niveau: <strong>{{ h.skillLevel }}</strong></p>
        <form (ngSubmit)="save()">
          <div class="field"><label>Téléphone</label><input [(ngModel)]="form.phone" name="phone" /></div>
          <div class="field"><label>Adresse</label><input [(ngModel)]="form.address" name="address" /></div>
          <div class="row">
            <div class="field"><label>Contact urgence (nom)</label><input [(ngModel)]="form.emergencyContactName" name="ecn" /></div>
            <div class="field"><label>Contact urgence (tél)</label><input [(ngModel)]="form.emergencyContactPhone" name="ecp" /></div>
          </div>
          <div class="field">
            <label>Niveau</label>
            <select [(ngModel)]="form.skillLevel" name="skill">
              <option value="DEBUTANT">Débutant</option>
              <option value="INTERMEDIAIRE">Intermédiaire</option>
              <option value="AVANCE">Avancé</option>
            </select>
          </div>
          <button class="primary" type="submit" [disabled]="busy()">Enregistrer</button>
          @if (message()) { <p class="success">{{ message() }}</p> }
          @if (error()) { <p class="error">{{ error() }}</p> }
        </form>
      </div>
    } @else {
      <p>Chargement...</p>
    }
  `,
})
export class ProfileComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);

  hiker = signal<Hiker | null>(null);
  busy = signal(false);
  message = signal<string | null>(null);
  error = signal<string | null>(null);

  form = { phone: '', address: '', emergencyContactName: '', emergencyContactPhone: '', skillLevel: 'DEBUTANT' };

  ngOnInit(): void {
    const id = this.auth.session()?.hikerId;
    if (!id) return;
    this.api.getHiker(id).subscribe((h) => {
      this.hiker.set(h);
      this.form.skillLevel = h.skillLevel;
    });
  }

  save(): void {
    const id = this.auth.session()?.hikerId;
    if (!id) return;
    this.busy.set(true);
    this.message.set(null);
    this.error.set(null);
    const body: Partial<{ phone: string; address: string; emergencyContactName: string; emergencyContactPhone: string; skillLevel: string }> = {};
    if (this.form.phone) body.phone = this.form.phone;
    if (this.form.address) body.address = this.form.address;
    if (this.form.emergencyContactName) body.emergencyContactName = this.form.emergencyContactName;
    if (this.form.emergencyContactPhone) body.emergencyContactPhone = this.form.emergencyContactPhone;
    body.skillLevel = this.form.skillLevel;
    this.api.updateProfile(id, body).subscribe({
      next: () => { this.busy.set(false); this.message.set('Profil mis à jour.'); },
      error: (e) => { this.busy.set(false); this.error.set(e?.error?.message ?? 'Erreur'); },
    });
  }
}
