import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject, map, tap, throwError, catchError } from 'rxjs';
import { Router } from '@angular/router';
import { environment } from '@environments/environment';
import { ToastrService } from 'ngx-toastr';

export interface LoginRequest {
  usernameOrEmail: string;
  password: string;
}

export interface SignupRequest {
  username: string;
  email: string;
  password: string;
  firstName: string;
  lastName: string;
  phone?: string;
}

export interface JwtResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  id: number;
  username: string;
  email: string;
  roles: string[];
}

export interface UserResponse {
  id: number;
  username: string;
  email: string;
  firstName: string;
  lastName: string;
  fullName: string;
  phone: string;
  profileImage: string;
  enabled: boolean;
  roles: string[];
  lastLogin: string;
  createdAt: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  errors?: string[];
  timestamp: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private toastr = inject(ToastrService);

  private currentUserSubject = new BehaviorSubject<UserResponse | null>(null);
  currentUser$ = this.currentUserSubject.asObservable();

  private isAuthenticatedSubject = new BehaviorSubject<boolean>(this.hasToken());
  isAuthenticated$ = this.isAuthenticatedSubject.asObservable();

  private apiUrl = `${environment.apiUrl}/api/auth`;

  constructor() {
    this.loadCurrentUser();
  }

  login(credentials: LoginRequest): Observable<JwtResponse> {
    return this.http.post<ApiResponse<JwtResponse>>(`${this.apiUrl}/login`, credentials)
      .pipe(
        map(response => response.data),
        tap(jwtResponse => {
          this.setTokens(jwtResponse.accessToken, jwtResponse.refreshToken);
          this.currentUserSubject.next(this.mapToUserResponse(jwtResponse));
          this.isAuthenticatedSubject.next(true);
          this.toastr.success('Login successful', 'Welcome back!');
        }),
        catchError(error => {
          const message = error.error?.message || 'Login failed';
          this.toastr.error(message, 'Authentication Error');
          return throwError(() => error);
        })
      );
  }

  register(request: SignupRequest): Observable<JwtResponse> {
    return this.http.post<ApiResponse<JwtResponse>>(`${this.apiUrl}/register`, request)
      .pipe(
        map(response => response.data),
        tap(jwtResponse => {
          this.setTokens(jwtResponse.accessToken, jwtResponse.refreshToken);
          this.currentUserSubject.next(this.mapToUserResponse(jwtResponse));
          this.isAuthenticatedSubject.next(true);
          this.toastr.success('Registration successful', 'Welcome!');
        }),
        catchError(error => {
          const message = error.error?.message || 'Registration failed';
          this.toastr.error(message, 'Registration Error');
          return throwError(() => error);
        })
      );
  }

  logout(): void {
    localStorage.removeItem(environment.tokenKey);
    localStorage.removeItem(environment.refreshTokenKey);
    this.currentUserSubject.next(null);
    this.isAuthenticatedSubject.next(false);
    this.router.navigate(['/auth/login']);
    this.toastr.info('You have been logged out');
  }

  getProfile(): Observable<UserResponse> {
    return this.http.get<ApiResponse<UserResponse>>(`${this.apiUrl}/profile`)
      .pipe(map(response => response.data));
  }

  updateProfile(id: number, data: { firstName: string; lastName: string; email: string; phone?: string }): Observable<UserResponse> {
    return this.http.put<ApiResponse<UserResponse>>(`${environment.apiUrl}/api/profile`, data)
      .pipe(
        map(response => response.data),
        tap(user => {
          this.currentUserSubject.next(user);
        }),
        catchError(error => {
          this.toastr.error(error.error?.message || 'Failed to update profile');
          return throwError(() => error);
        })
      );
  }

  changePassword(request: ChangePasswordRequest): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.apiUrl}/change-password`, request)
      .pipe(
        map(() => undefined),
        tap(() => this.toastr.success('Password changed successfully')),
        catchError(error => {
          this.toastr.error(error.error?.message || 'Failed to change password');
          return throwError(() => error);
        })
      );
  }

  refreshToken(): Observable<JwtResponse> {
    const refreshToken = this.getRefreshToken();
    if (!refreshToken) {
      this.logout();
      return throwError(() => new Error('No refresh token'));
    }
    return this.http.post<ApiResponse<JwtResponse>>(`${this.apiUrl}/refresh?refreshToken=${refreshToken}`, {})
      .pipe(
        map(response => response.data),
        tap(jwtResponse => {
          this.setTokens(jwtResponse.accessToken, jwtResponse.refreshToken);
        }),
        catchError(error => {
          this.logout();
          return throwError(() => error);
        })
      );
  }

  getAccessToken(): string | null {
    return localStorage.getItem(environment.tokenKey);
  }

  getRefreshToken(): string | null {
    return localStorage.getItem(environment.refreshTokenKey);
  }

  isAuthenticated(): boolean {
    return this.hasToken();
  }

  hasRole(role: string): boolean {
    const user = this.currentUserSubject.value;
    return user?.roles?.includes(role) || false;
  }

  hasAnyRole(roles: string[]): boolean {
    return roles.some(role => this.hasRole(role));
  }

  private setTokens(accessToken: string, refreshToken: string): void {
    localStorage.setItem(environment.tokenKey, accessToken);
    localStorage.setItem(environment.refreshTokenKey, refreshToken);
  }

  private hasToken(): boolean {
    return !!localStorage.getItem(environment.tokenKey);
  }

  private loadCurrentUser(): void {
    const token = this.getAccessToken();
    if (token) {
      this.getProfile().subscribe({
        next: user => {
          this.currentUserSubject.next(user);
          this.isAuthenticatedSubject.next(true);
        },
        error: () => {
          this.logout();
        }
      });
    }
  }

  private mapToUserResponse(jwt: JwtResponse): UserResponse {
    return {
      id: jwt.id,
      username: jwt.username,
      email: jwt.email,
      firstName: '',
      lastName: '',
      fullName: jwt.username,
      phone: '',
      profileImage: '',
      enabled: true,
      roles: jwt.roles,
      lastLogin: new Date().toISOString(),
      createdAt: new Date().toISOString()
    };
  }
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
  confirmPassword: string;
}
