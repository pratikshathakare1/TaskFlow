import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  standalone: true,
  selector: 'app-stub-404',
  imports: [RouterLink],
  template: `
    <div class="container py-5 text-center">
      <h1 class="display-5 fw-bold">404</h1>
      <p class="text-muted">The page you’re looking for doesn’t exist.</p>
      <div class="mt-3">
        <a class="btn btn-primary me-2" routerLink="/dashboard">Go to Dashboard</a>
        <a class="btn btn-outline-secondary" routerLink="/login">Back to Login</a>
      </div>
    </div>
  `
})
export class Stub404Component {}