import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Hike, Hiker, Trail } from '../models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBase;

  listHikes(params: { trailName?: string; date?: string; difficulty?: string; hikerId?: string } = {}): Observable<Hike[]> {
    const qs = new URLSearchParams();
    if (params.trailName) qs.set('trailName', params.trailName);
    if (params.date) qs.set('date', params.date);
    if (params.difficulty) qs.set('difficulty', params.difficulty);
    if (params.hikerId) qs.set('hikerId', params.hikerId);
    const query = qs.toString();
    return this.http.get<Hike[]>(`${this.base}/api/hikes${query ? '?' + query : ''}`, { withCredentials: true });
  }

  getHike(id: string): Observable<Hike> {
    return this.http.get<Hike>(`${this.base}/api/hikes/${id}`, { withCredentials: true });
  }

  createHike(body: {
    organizerId: string;
    title: string;
    description: string;
    trailId: string;
    startDateTime: string;
    expectedDurationMinutes: number;
    registrationDeadline: string;
    capacity: number;
  }): Observable<unknown> {
    return this.http.post(`${this.base}/api/hikes`, body, { withCredentials: true });
  }

  cancelHike(id: string, reason: string, actorId: string): Observable<unknown> {
    return this.http.post(`${this.base}/api/hikes/${id}/cancel`, { reason, actorId }, { withCredentials: true });
  }

  closeHike(id: string): Observable<unknown> {
    return this.http.post(`${this.base}/api/hikes/${id}/close`, {}, { withCredentials: true });
  }

  signUp(hikeId: string, hikerId: string): Observable<unknown> {
    return this.http.post(`${this.base}/api/hikes/${hikeId}/signups`, { hikerId }, { withCredentials: true });
  }

  cancelSignUp(hikeId: string, registrationId: string, hikerId: string): Observable<unknown> {
    return this.http.delete(`${this.base}/api/hikes/${hikeId}/signups/${registrationId}?hikerId=${encodeURIComponent(hikerId)}`, { withCredentials: true });
  }

  listTrails(): Observable<Trail[]> {
    return this.http.get<Trail[]>(`${this.base}/api/trails`, { withCredentials: true });
  }

  registerHiker(body: {
    invitationCode: string;
    email: string;
    firstName: string;
    lastName: string;
    phone: string;
    address: string;
    dateOfBirth: string;
    emergencyContactName: string;
    emergencyContactPhone: string;
    skillLevel: string;
    waiverAccepted: boolean;
    guardianName?: string;
  }): Observable<unknown> {
    return this.http.post(`${this.base}/api/hikers`, body, { withCredentials: true });
  }

  getHiker(id: string): Observable<Hiker> {
    return this.http.get<Hiker>(`${this.base}/api/hikers/${id}`, { withCredentials: true });
  }

  updateProfile(id: string, body: Partial<{ phone: string; address: string; emergencyContactName: string; emergencyContactPhone: string; skillLevel: string }>): Observable<unknown> {
    return this.http.put(`${this.base}/api/hikers/${id}/profile`, body, { withCredentials: true });
  }

  triggerCloseHikes(): Observable<unknown> {
    return this.http.post(`${this.base}/admin/scheduler/close-hikes`, {}, { withCredentials: true });
  }

  triggerSendReminders(): Observable<unknown> {
    return this.http.post(`${this.base}/admin/scheduler/send-reminders`, {}, { withCredentials: true });
  }
}
