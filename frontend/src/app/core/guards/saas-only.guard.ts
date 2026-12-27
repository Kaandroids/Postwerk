import { inject } from '@angular/core';
import { CanMatchFn, Router } from '@angular/router';
import { InstanceConfigService } from '../services/instance-config.service';

/**
 * Keeps hosted-SaaS pages (landing, pricing, legal texts of postwerk.io, public onboarding wizard)
 * out of a self-hosted install: there they redirect to the app, which sends a logged-out visitor
 * to the login page.
 */
export const saasOnlyGuard: CanMatchFn = () =>
  inject(InstanceConfigService).selfHosted ? inject(Router).parseUrl('/dashboard') : true;
