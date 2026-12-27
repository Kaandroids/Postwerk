import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';

/** Public description of this instance, from GET /config. */
export interface InstanceConfig {
  /** Self-hosted install: no landing page, pricing, legal pages or email verification. */
  selfHosted: boolean;
  /** Whether the sign-up form accepts new accounts right now. */
  registrationOpen: boolean;
  /** No account exists yet: the first sign-up becomes the instance admin. */
  setupRequired: boolean;
  /** A Gemini API key is configured on the server. */
  aiEnabled: boolean;
  /** System mail (password reset) is actually sent. */
  mailEnabled: boolean;
}

/** Hosted-SaaS behaviour, used until /config answers or when it cannot be reached. */
const SAAS_DEFAULTS: InstanceConfig = {
  selfHosted: false,
  registrationOpen: true,
  setupRequired: false,
  aiEnabled: true,
  mailEnabled: true,
};

/** Loads the instance configuration once at startup (see app.config.ts) and exposes it as signals. */
@Injectable({ providedIn: 'root' })
export class InstanceConfigService {
  private readonly http = inject(HttpClient);
  private readonly state = signal<InstanceConfig>(SAAS_DEFAULTS);

  readonly config = this.state.asReadonly();

  get selfHosted(): boolean {
    return this.state().selfHosted;
  }

  async load(): Promise<void> {
    try {
      const cfg = await firstValueFrom(this.http.get<InstanceConfig>(`${environment.apiUrl}/config`));
      this.state.set({ ...SAAS_DEFAULTS, ...cfg });
    } catch {
      // Older backend or API down: keep the SaaS defaults so the app still renders.
    }
  }
}
