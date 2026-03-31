import { Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../core/auth.service';

@Component({
  standalone: true,
  selector: 'app-login',
  imports: [ReactiveFormsModule, CommonModule, RouterLink],
  templateUrl: './login.component.html'
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);

  submitting = signal(false);
  serverError = signal<string | null>(null);
  showPassword = signal(false);

  form = this.fb.group({
    email: ['anshu@gmail.com', [Validators.required, Validators.email]],
    password: ['Anshu@123', [Validators.required]]
  });

  togglePassword() {
    this.showPassword.set(!this.showPassword());
  }

  submit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true); this.serverError.set(null);

    const { email, password } = this.form.value;
    this.auth.login(email!, password!).subscribe({
      next: () => { /* AuthService navigates to /dashboard on success */ },
      error: (err) => {
        this.serverError.set(err?.error?.error || 'Invalid email or password. Please try again.');
        this.submitting.set(false);
      }
    });
  }
}