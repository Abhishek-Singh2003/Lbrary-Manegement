import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, finalize, throwError } from 'rxjs';
import { LoadingService } from '../services/loading.service';
import { ToastService } from '../services/toast.service';

export const httpInterceptor: HttpInterceptorFn = (req, next) => {
  const loading = inject(LoadingService);
  const toast   = inject(ToastService);

  loading.show();

  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      // Only show toast for real HTTP/network errors (status === 0 or >= 400).
      // Sometimes a non-HTTP error (e.g. JSON parse error) can arrive with status 200;
      // showing "Request failed (200)" is misleading. Log those and avoid the toast.
      const isHttpErrorStatus = err.status === 0 || err.status >= 400;

      if (isHttpErrorStatus) {
        const message = err.error?.message
          ?? err.error?.data
          ?? `Request failed (${err.status})`;
        toast.error(message);
      } else {
        // Non-error HTTP status (e.g. 200) but an exception occurred (parse, etc.).
        // Log for debugging but don't show a confusing error toast to the user.
        // Developers can inspect the console or backend responses to fix the root cause.
        // eslint-disable-next-line no-console
        console.warn('Non-HTTP error received in interceptor (status 200):', err);
      }

      return throwError(() => err);
    }),
    finalize(() => loading.hide())
  );
};
