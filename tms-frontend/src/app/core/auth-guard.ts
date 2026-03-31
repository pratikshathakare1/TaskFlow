import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from './auth.service';

export const AuthGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuthenticated) {
    return true;
  }

  // ✅ IMPORTANT: trigger backend logout
  authService.logout();

  // optional return (navigation already handled in logout)
  return router.parseUrl('/login');
};
