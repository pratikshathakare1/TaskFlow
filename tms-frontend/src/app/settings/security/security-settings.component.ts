import { Component, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SettingsService } from '../services/settings.service';

@Component({
  selector: 'app-security-settings',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './security-settings.component.html',
})
export class SecuritySettingsComponent {

  private settings = inject(SettingsService);

  currentPassword = '';
  newPassword = '';
  confirmPassword = '';

  saving = signal(false);
  error = signal<string | null>(null);
  success = signal(false);

  changePassword(): void {
    this.error.set(null);
    this.success.set(false);

    if (!this.currentPassword || !this.newPassword) {
      this.error.set('All fields are required');
      return;
    }

    if (this.newPassword.length < 8) {
      this.error.set('New password must be at least 8 characters');
      return;
    }

    if (this.newPassword !== this.confirmPassword) {
      this.error.set('New passwords do not match');
      return;
    }

    this.saving.set(true);

    this.settings.changePassword({
      currentPassword: this.currentPassword,
      newPassword: this.newPassword,
    }).subscribe({
      next: () => {
        this.currentPassword = '';
        this.newPassword = '';
        this.confirmPassword = '';
        this.success.set(true);
        this.saving.set(false);
      },
      error: err => {
        this.error.set(err.error?.message ?? 'Failed to change password');
        this.saving.set(false);
      }
    });
  }
}