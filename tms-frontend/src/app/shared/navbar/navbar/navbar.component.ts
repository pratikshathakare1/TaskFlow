import { Component, OnInit, signal, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink, Router } from '@angular/router';
import { AuthService } from '../../../core/auth.service';
import { AdminShellComponent } from '../../../admin/admin-shell.component';

type UserLite = { id?: number; fullName?: string; email?: string } | null;

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './navbar.component.html'
})
export class NavbarComponent implements OnInit {
  private router = inject(Router);
  auth = inject(AuthService);

  user = signal<UserLite>(null);
  greeting = signal<string>('Hello');

  ngOnInit(): void {
    this.readUser();
    this.computeGreeting();
    // refresh greeting/user on any navigation (e.g., after login/logout)
    this.router.events.subscribe(() => {
      this.readUser();
      this.computeGreeting();
    });
  }

  isAdmin() {
  return this.auth.isAdmin();
}
  private readUser() {
    try {
      const raw = localStorage.getItem('taskflow_user');
      this.user.set(raw ? JSON.parse(raw) : null);
    } catch {
      this.user.set(null);
    }
  }

  private computeGreeting() {
    const hour = new Date().getHours();
    const base =
      hour < 12 ? 'Good morning' :
        hour < 17 ? 'Good afternoon' :
          'Good evening';
    this.greeting.set(base);
  }

  displayName(): string {
    const u = this.user();
    if (!u?.fullName) return 'there';
    const parts = u.fullName.trim().split(/\s+/);
    return parts[0] || u.fullName; // first name
  }

  goHome(): void {
  if (this.auth.isAdmin()) {
    this.router.navigate(['/admin']);
  } else {
    this.router.navigate(['/dashboard']);
  }
}

  logout() { this.auth.logout(); }
}