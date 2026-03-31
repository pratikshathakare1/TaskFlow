import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';

export const GuestGuard: CanActivateFn = () => {
  const token = localStorage.getItem('taskflow_token');
  const router = inject(Router);
  return token ? router.parseUrl('/dashboard') : true;
};