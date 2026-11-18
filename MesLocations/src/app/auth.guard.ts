import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './services/auth.service';

/** Seuls les utilisateurs connectés peuvent voir le catalogue. */
export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  authService.loadToken();

  if (authService.isloggedIn) {
    return true;
  }

  router.navigate(['/login']);
  return false;
};
