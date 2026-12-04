import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../services/api.service';

@Component({
  selector: 'app-register-hiker',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="card" style="max-width: 600px; margin: 1rem auto;">
      <h2>Inscription membre</h2>
      <form (ngSubmit)="submit()">
        <div class="row">
          <div class="field"><label>Code d'invitation</label><input [(ngModel)]="form.invitationCode" name="code" required /></div>
          <div class="field"><label>Email</label><input type="email" [(ngModel)]="form.email" name="email" required /></div>
        </div>
        <div class="row">
          <div class="field"><label>Prénom</label><input [(ngModel)]="form.firstName" name="firstName" required /></div>
          <div class="field"><label>Nom</label><input [(ngModel)]="form.lastName" name="lastName" required /></div>
        </div>
        <div class="row">
          <div class="field"><label>Téléphone</label><input [(ngModel)]="form.phone" name="phone" required /></div>
          <div class="field"><label>Date de naissance</label><input type="date" [(ngModel)]="form.dateOfBirth" name="dob" required /></div>
        </div>
        <div class="field"><label>Adresse</label><input [(ngModel)]="form.address" name="address" required /></div>
        <div class="row">
          <div class="field"><label>Contact urgence (nom)</label><input [(ngModel)]="form.emergencyContactName" name="ecn" required /></div>
          <div class="field"><label>Contact urgence (tél)</label><input [(ngModel)]="form.emergencyContactPhone" name="ecp" required /></div>
        </div>
        <div class="row">
          <div class="field">
            <label>Niveau</label>
            <select [(ngModel)]="form.skillLevel" name="skill">
              <option value="DEBUTANT">Débutant</option>
              <option value="INTERMEDIAIRE">Intermédiaire</option>
              <option value="AVANCE">Avancé</option>
            </select>
          </div>
          <div class="field"><label>Nom du tuteur (si mineur)</label><input [(ngModel)]="form.guardianName" name="guardian" /></div>
        </div>
        <div class="field">
          <label><input type="checkbox" [(ngModel)]="form.waiverAccepted" name="waiver" style="width:auto; margin-right:0.5rem" />J'accepte la décharge de responsabilité</label>
        </div>
        <button class="primary" type="submit" [disabled]="loading()">S'inscrire</button>
        @if (error()) { <p class="error">{{ error() }}</p> }
        @if (success()) { <p class="success">Inscription réussie. Vous pouvez vous connecter.</p> }
      </form>
    </div>
  `,
})
export class RegisterHikerComponent {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  loading = signal(false);
  error = signal<string | null>(null);
  success = signal(false);
  form = {
    invitationCode: '',
    email: '',
    firstName: '',
    lastName: '',
    phone: '',
    address: '',
    dateOfBirth: '',
    emergencyContactName: '',
    emergencyContactPhone: '',
    skillLevel: 'DEBUTANT',
    waiverAccepted: false,
    guardianName: '',
  };

  submit(): void {
    this.loading.set(true);
    this.error.set(null);
    this.api.registerHiker(this.form).subscribe({
      next: () => {
        this.success.set(true);
        this.loading.set(false);
        setTimeout(() => this.router.navigate(['/login']), 1500);
      },
      error: (e) => {
        this.loading.set(false);
        this.error.set(e?.error?.message ?? 'Erreur lors de l\'inscription');
      },
    });
  }
}
