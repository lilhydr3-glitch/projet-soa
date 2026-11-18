import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './services/auth.service';

/** Seul l'admin peut ajouter ou modifier une voiture. */
export const voitureGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  authService.loadToken();

  if (authService.isAdmin()) {
    return true;
  }

  router.navigate(['app-forbidden']);
  return false;
};
