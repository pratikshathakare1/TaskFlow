import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  standalone: true,
  selector: 'app-admin-settings',
  imports: [CommonModule],
  template: `
    <div class="container py-3">
      <h2 class="h5 fw-bold mb-3">Settings</h2>
      <div class="alert alert-secondary">Admin settings coming soon.</div>
    </div>
  `
})
export class AdminSettingsComponent {}