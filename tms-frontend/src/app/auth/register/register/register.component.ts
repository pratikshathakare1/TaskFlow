import { Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth.service';
import { CommonModule } from '@angular/common';

@Component({
  standalone: true,
  selector: 'app-register',
  imports: [ReactiveFormsModule, CommonModule, RouterLink],
  templateUrl: './register.component.html'
})
export class RegisterComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);

  submitting = signal(false);
  serverError = signal<string | null>(null);

  // Strength meter UI state
  strength = 0;
  strengthLabel = 'Weak';

  form = this.fb.group({
    fullName: ['', [Validators.required]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    confirmPassword: ['', [Validators.required]]
  }, { validators: [(group:any) =>
        group.value.password === group.value.confirmPassword ? null : { mismatch: true }
  ]});

  onPasswordInput() {
    const v = this.form.value.password || '';
    this.updateStrength(v);
  }

  private updateStrength(pw: string) {
    // Simple strength heuristic: length + variety (lower/upper/digit/special)
    let score = 0;
    if (pw.length >= 8) score++;
    if (/[a-z]/.test(pw)) score++;
    if (/[A-Z]/.test(pw)) score++;
    if (/\d/.test(pw)) score++;
    if (/[^A-Za-z0-9]/.test(pw)) score++;

    // Clamp 0..5
    this.strength = Math.max(0, Math.min(5, score));

    if (this.strength >= 4) this.strengthLabel = 'Good';
    else if (this.strength === 3) this.strengthLabel = 'Medium';
    else this.strengthLabel = 'Weak';
  }

  submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true); this.serverError.set(null);

    const { fullName, email, password, confirmPassword } = this.form.value;
    this.auth.register(fullName!, email!, password!, confirmPassword!).subscribe({
      next: () => window.location.href = '/login',
      error: (err) => {
        this.serverError.set(err?.error?.error || 'Registration failed');
        this.submitting.set(false);
      }
    });
  }
}
