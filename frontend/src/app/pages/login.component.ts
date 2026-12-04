import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="card" style="max-width: 400px; margin: 2rem auto;">
      <h2>Connexion</h2>
      <form (ngSubmit)="submit()">
        <div class="field">
          <label>Email</label>
          <input type="email" [(ngModel)]="email" name="email" required />
        </div>
        <div class="field">
          <label>Mot de passe</label>
          <input type="password" [(ngModel)]="password" name="password" required />
        </div>
        <button class="primary" type="submit" [disabled]="loading()">Se connecter</button>
        @if (error()) { <p class="error">{{ error() }}</p> }
      </form>
      <p class="muted" style="margin-top: 1rem;">
        Comptes de démo:<br />
        admin&#64;cairn.ca / admin123<br />
        organizer&#64;cairn.ca / org123<br />
        hiker&#64;cairn.ca / hiker123
      </p>
    </div>
  `,
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  email = '';
  password = '';
  loading = signal(false);
  error = signal<string | null>(null);

  submit(): void {
    this.loading.set(true);
    this.error.set(null);
    this.auth.login(this.email, this.password).subscribe({
      next: () => this.router.navigate(['/hikes']),
      error: (e) => {
        this.loading.set(false);
        this.error.set(e?.error?.message ?? 'Identifiants invalides');
      },
    });
  }
}
