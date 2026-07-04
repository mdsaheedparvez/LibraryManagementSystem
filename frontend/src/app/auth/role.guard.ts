import { Injectable, inject } from '@angular/core';
import { CanActivateChild, Router, UrlTree, ActivatedRouteSnapshot } from '@angular/router';
import { Observable, map, take } from 'rxjs';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class RoleGuard implements CanActivateChild {
  private authService = inject(AuthService);
  private router = inject(Router);

  canActivateChild(route: ActivatedRouteSnapshot): Observable<boolean | UrlTree> {
    const requiredRoles = route.data['roles'] as string[];

    return this.authService.currentUser$.pipe(
      take(1),
      map(user => {
        if (!user) {
          return this.router.createUrlTree(['/auth/login']);
        }

        const hasRequiredRole = requiredRoles.some(role => user.roles.includes(role));
        if (hasRequiredRole) {
          return true;
        }

        this.router.navigate(['/dashboard']);
        return false;
      })
    );
  }
}
