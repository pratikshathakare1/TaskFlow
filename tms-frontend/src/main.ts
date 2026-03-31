// src/main.ts
import { bootstrapApplication } from '@angular/platform-browser';
import {
  provideRouter,
  withInMemoryScrolling,
  Router,
  NavigationEnd,
  RouterOutlet
} from '@angular/router';
import { routes } from './app/app.routes';
import {
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';
import { tokenInterceptor } from './app/core/token-interceptor';

import { Component, inject } from '@angular/core';
import { filter } from 'rxjs/operators';
import { NavbarComponent } from './app/shared/navbar/navbar/navbar.component';
import { NgIf } from '@angular/common';
import { ThemeService } from './app/settings/services/theme.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [NavbarComponent, RouterOutlet, NgIf],
  template: `
    <app-navbar *ngIf="showNavbar"></app-navbar>
    <router-outlet></router-outlet>
  `
})
class AppComponent {

  showNavbar = true;

  private router = inject(Router);
  private themeService = inject(ThemeService);

  constructor() {
    // ✅ Initialize theme on app startup
    this.themeService.init();

    // Navbar visibility logic
    this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe(ev => {
        const url = ev.urlAfterRedirects || ev.url || '';
        this.showNavbar =
          !(url.startsWith('/login') || url.startsWith('/register'));
      });
  }
}

bootstrapApplication(AppComponent, {
  providers: [
    provideRouter(
      routes,
      withInMemoryScrolling({
        anchorScrolling: 'enabled',
        scrollPositionRestoration: 'enabled'
      })
    ),
    provideHttpClient(withInterceptors([tokenInterceptor]))
  ]
});