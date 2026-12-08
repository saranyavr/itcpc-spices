import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const isLogin = req.url.includes('/auth/login');
  const authReq = auth.token && !isLogin ? req.clone({ setHeaders: { Authorization: `Bearer ${auth.token}` } }) : req;

  return next(authReq).pipe(
    catchError((err) => {
      if (err.status === 401 && !isLogin) {
        auth.logout();
        router.navigateByUrl('/login');
      }
      return throwError(() => err);
    }),
  );
};