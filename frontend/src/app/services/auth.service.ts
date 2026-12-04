import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Session } from '../models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBase;

  readonly session = signal<Session | null>(null);

  login(email: string, password: string): Observable<Session> {
    return this.http.post<Session>(`${this.base}/api/auth/login`, { email, password }, { withCredentials: true })
      .pipe(tap((s) => this.session.set(s)));
  }

  logout(): Observable<unknown> {
    return this.http.post(`${this.base}/api/auth/logout`, {}, { withCredentials: true })
      .pipe(tap(() => this.session.set(null)));
  }

  refresh(): Observable<Session> {
    return this.http.get<Session>(`${this.base}/api/auth/me`, { withCredentials: true })
      .pipe(tap((s) => this.session.set(s)));
  }
}
