import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ToastrService } from 'ngx-toastr';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const toastr = inject(ToastrService);

  return next(req).pipe(
    catchError(error => {
      let errorMessage = 'An unexpected error occurred';

      if (error.error instanceof ErrorEvent) {
        // Client-side error
        errorMessage = error.error.message;
      } else {
        // Server-side error
        switch (error.status) {
          case 400:
            errorMessage = error.error?.message || 'Bad request';
            if (error.error?.errors) {
              errorMessage = error.error.errors.join(', ');
            }
            break;
          case 401:
            // Don't show toast for 401 - handled by auth interceptor
            break;
          case 403:
            errorMessage = 'You do not have permission to perform this action';
            toastr.error(errorMessage, 'Access Denied');
            break;
          case 404:
            errorMessage = error.error?.message || 'Resource not found';
            break;
          case 409:
            errorMessage = error.error?.message || 'Resource already exists';
            toastr.error(errorMessage, 'Conflict');
            break;
          case 422:
            errorMessage = error.error?.message || 'Validation failed';
            toastr.error(errorMessage, 'Validation Error');
            break;
          case 500:
            errorMessage = 'Internal server error. Please try again later.';
            toastr.error(errorMessage, 'Server Error');
            break;
          default:
            toastr.error(errorMessage, 'Error');
        }
      }

      return throwError(() => error);
    })
  );
};
