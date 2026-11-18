import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';

import { AuthService } from './auth.service';

export const tokenInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const jwt = authService.getToken();
  const toExclude = ['/login', '/register'];

  // Pas de header Authorization pour le login / register (pas encore de token).
  if (!jwt || toExclude.some((url) => req.url.search(url) !== -1)) {
    return next(req);
  }

  const reqWithToken = req.clone({
    setHeaders: { Authorization: 'Bearer ' + jwt },
  });
  return next(reqWithToken);
};
