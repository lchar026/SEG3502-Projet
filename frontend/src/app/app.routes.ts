import { Routes } from '@angular/router';
import { authGuard } from './services/auth.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'hikes', pathMatch: 'full' },
  { path: 'login', loadComponent: () => import('./pages/login.component').then((m) => m.LoginComponent) },
  { path: 'register', loadComponent: () => import('./pages/register-hiker.component').then((m) => m.RegisterHikerComponent) },
  { path: 'hikes', loadComponent: () => import('./pages/hike-list.component').then((m) => m.HikeListComponent) },
  { path: 'hikes/new', canActivate: [authGuard], loadComponent: () => import('./pages/create-hike.component').then((m) => m.CreateHikeComponent) },
  { path: 'hikes/:id', loadComponent: () => import('./pages/hike-detail.component').then((m) => m.HikeDetailComponent) },
  { path: 'profile', canActivate: [authGuard], loadComponent: () => import('./pages/profile.component').then((m) => m.ProfileComponent) },
  { path: 'admin', canActivate: [authGuard], loadComponent: () => import('./pages/admin.component').then((m) => m.AdminComponent) },
  { path: '**', redirectTo: 'hikes' },
];
