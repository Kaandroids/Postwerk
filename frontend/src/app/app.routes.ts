import { inject } from '@angular/core';
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { guestGuard } from './core/guards/guest.guard';
import { saasOnlyGuard } from './core/guards/saas-only.guard';
import { InstanceConfigService } from './core/services/instance-config.service';

/** Self-hosted installs open on the app itself; the hosted SaaS opens on its landing page. */
const homeRedirect = () => (inject(InstanceConfigService).selfHosted ? 'dashboard' : 'landing');

export const routes: Routes = [
  { path: '', redirectTo: homeRedirect, pathMatch: 'full' },
  { path: 'landing', loadChildren: () => import('./features/landing/landing.routes'), canMatch: [saasOnlyGuard] },
  { path: 'auth', loadChildren: () => import('./features/auth/auth.routes'), canActivate: [guestGuard] },
  { path: 'legal', loadChildren: () => import('./features/legal/legal.routes'), canMatch: [saasOnlyGuard] },
  { path: 'docs', loadChildren: () => import('./features/docs/docs.routes') },
  { path: 'getstarted', loadChildren: () => import('./features/getstarted/getstarted.routes'), canMatch: [saasOnlyGuard] },
  { path: 'dashboard', loadChildren: () => import('./features/dashboard/dashboard.routes'), canActivate: [authGuard] },
  { path: '**', redirectTo: homeRedirect },
];
