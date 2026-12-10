import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from './auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  if (request.url.startsWith('http://localhost:8080/api/auth/')) {
    return next(request);
  }

  const token = auth.accessToken();
  const authorized = request.clone({
    withCredentials: true,
    ...(token ? { setHeaders: { Authorization: `Bearer ${token}` } } : {}),
  });

  return next(authorized).pipe(
    catchError((error: unknown) => {
      if (
        !(error instanceof HttpErrorResponse) ||
        error.status !== 401 ||
        !auth.account()
      ) {
        return throwError(() => error);
      }
      return auth.refreshAccessToken().pipe(
        switchMap((freshToken) =>
          next(request.clone({
            withCredentials: true,
            setHeaders: { Authorization: `Bearer ${freshToken}` },
          })),
        ),
        catchError((refreshError: unknown) => {
          auth.clearSession();
          return throwError(() => refreshError);
        }),
      );
    }),
  );
};
