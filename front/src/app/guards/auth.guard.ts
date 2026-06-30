import { Injectable } from '@angular/core';
import {
  CanActivate,
  Router,
  ActivatedRouteSnapshot,
  RouterStateSnapshot,
} from '@angular/router';
import { TokenStorageService } from '../services/token-storage.service';

@Injectable({
  providedIn: 'root',
})
export class AuthGuard implements CanActivate {
  constructor(
    private router: Router,
    private tokenStorage: TokenStorageService
  ) {}

  canActivate(
    route: ActivatedRouteSnapshot,
    state: RouterStateSnapshot
  ): boolean {
    const token = this.tokenStorage.getToken();
    const user = this.tokenStorage.getUser();

    console.log('AuthGuard → token:', token);
    console.log('AuthGuard → user:', user);

    // ❌ Not logged in
    if (!token) {
      this.router.navigate(['/login']);
      return false;
    }

    const userRole = (user?.role || '').toUpperCase();

    // 🔐 NEW: Multi-role support
    if (route.data?.['roles']) {
      const allowedRoles: string[] = route.data['roles'].map((r: string) =>
        r.toUpperCase()
      );

      if (!allowedRoles.includes(userRole)) {
        console.warn(
          `Access denied. Allowed: ${allowedRoles}, User has: ${userRole}`
        );
        this.router.navigate(['/dashboard']);
        return false;
      }
    }

    // 🔐 OLD: Single role support (still works for other routes)
    if (route.data?.['role']) {
      const requiredRole = route.data['role'].toUpperCase();

      if (userRole !== requiredRole) {
        console.warn(
          `Access denied. Required: ${requiredRole}, User has: ${userRole}`
        );
        this.router.navigate(['/dashboard']);
        return false;
      }
    }

    return true;
  }
}