import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router, UrlTree, provideRouter } from '@angular/router';
import { InstanceConfigService } from './instance-config.service';
import { saasOnlyGuard } from '../guards/saas-only.guard';

describe('InstanceConfigService', () => {
  let service: InstanceConfigService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    service = TestBed.inject(InstanceConfigService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('behaves as the hosted SaaS before the config is loaded', () => {
    expect(service.selfHosted).toBe(false);
    expect(service.config().registrationOpen).toBe(true);
  });

  it('load() applies the server config', async () => {
    const done = service.load();
    http.expectOne('/api/v1/config').flush({
      selfHosted: true, registrationOpen: true, setupRequired: true, aiEnabled: false, mailEnabled: false,
    });
    await done;
    expect(service.selfHosted).toBe(true);
    expect(service.config().setupRequired).toBe(true);
    expect(service.config().aiEnabled).toBe(false);
  });

  it('load() keeps the SaaS defaults when the endpoint fails', async () => {
    const done = service.load();
    http.expectOne('/api/v1/config').flush('nope', { status: 404, statusText: 'Not Found' });
    await done;
    expect(service.selfHosted).toBe(false);
  });

  describe('saasOnlyGuard', () => {
    const run = () => TestBed.runInInjectionContext(() => saasOnlyGuard({} as never, []));

    it('lets SaaS pages through on the hosted SaaS', () => {
      expect(run()).toBe(true);
    });

    it('redirects SaaS pages to the app on a self-hosted instance', async () => {
      const done = service.load();
      http.expectOne('/api/v1/config').flush({
        selfHosted: true, registrationOpen: true, setupRequired: false, aiEnabled: true, mailEnabled: false,
      });
      await done;
      const result = run();
      expect(result).toBeInstanceOf(UrlTree);
      expect(TestBed.inject(Router).serializeUrl(result as UrlTree)).toBe('/dashboard');
    });
  });
});
