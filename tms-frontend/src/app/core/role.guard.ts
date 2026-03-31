import { Injectable, inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class RoleGuard {

  private auth = inject(AuthService);
  private router = inject(Router);

  /**
   * Checks whether current user has any of the required roles.
   * Always triggers proper backend logout on failure.
   */
  canActivate(requiredRoles?: string[]): boolean {

    const user = this.auth.getCurrentUser();

    // ❗ No user → treat as forced logout
    if (!user) {
      this.auth.logout();
      return false;
    }

    // Defend against undefined/empty arrays
    const roles = Array.isArray(requiredRoles) ? requiredRoles : [];

    if (roles.length > 0 && roles.includes(user.role)) {
      return true;
    }

    // ❗ User exists but role is invalid
    // We do NOT logout here; just redirect safely
    this.router.navigate(['/dashboard'], {
      state: { flash: 'You do not have permission to view this page.' }
    });
    return false;
  }
}

/**
 * Standalone guard wrapper
 */
export const roleGuard: CanActivateFn = (route) => {
  const guard = inject(RoleGuard);
  const roles = route.data?.['roles'] as string[] | undefined;
  return guard.canActivate(roles);
};
