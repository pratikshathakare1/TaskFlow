import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SettingsService, UserProfile } from '../services/settings.service';
import { AuthService } from '../../core/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-profile-settings',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile-settings.component.html',
})
export class ProfileSettingsComponent implements OnInit {

  private settings = inject(SettingsService);
  private auth = inject(AuthService);
  private router = inject(Router);

  profile = signal<UserProfile | null>(null);
  saving = signal(false);
  error = signal<string | null>(null);
  success = signal(false);

  // form fields
  fullName = '';
  email = '';
  avatarColour = '#2563EB';
  bio = '';
  currentPassword = '';

  // delete account
  confirmEmail = '';

  ngOnInit(): void {
    this.settings.getProfile().subscribe(profile => {
      this.profile.set(profile);
      this.fullName = profile.fullName;
      this.email = profile.email;
      this.avatarColour = profile.avatarColour ?? '#2563EB';
      this.bio = profile.bio ?? '';
    });
  }

  save(): void {
    this.error.set(null);
    this.success.set(false);
    this.saving.set(true);

    this.settings.updateProfile({
      fullName: this.fullName,
      email: this.email,
      currentPassword: this.currentPassword || undefined,
      avatarColour: this.avatarColour,
      bio: this.bio
    }).subscribe({
      next: updated => {
        // ✅ sync localStorage user so navbar updates
        const user = this.auth.getCurrentUser();
        if (user) {
          localStorage.setItem(
            'taskflow_user',
            JSON.stringify({
              ...user,
              fullName: updated.fullName,
              email: updated.email
            })
          );
        }

        this.currentPassword = '';
        this.success.set(true);
        this.saving.set(false);
      },
      error: err => {
        this.error.set(err.error?.message ?? 'Failed to update profile');
        this.saving.set(false);
      }
    });
  }

  deleteAccount(): void {
    if (!this.profile() || this.confirmEmail !== this.profile()!.email) {
      this.error.set('Email confirmation does not match');
      return;
    }

    this.settings.deleteAccount(this.confirmEmail).subscribe({
      next: () => {
        // ✅ logout & redirect
        this.auth.logout();
        this.router.navigate(['/login']);
      }
    });
  }
}
``