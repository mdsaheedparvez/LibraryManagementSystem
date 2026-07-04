import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { MatCardModule } from '@angular/material/card';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ToastrService } from 'ngx-toastr';
import { environment } from '@environments/environment';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterModule,
    MatCardModule, MatInputModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule
  ],
  template: `
    <div class="reset-container">
      <div class="reset-card-wrapper">
        <mat-card class="reset-card">
          <mat-card-header class="reset-header">
            <mat-icon class="header-icon">lock</mat-icon>
            <mat-card-title>Set New Password</mat-card-title>
            <mat-card-subtitle *ngIf="!resetSuccess">
              Enter your new password below
            </mat-card-subtitle>
          </mat-card-header>

          <mat-card-content>
            <!-- Token Error -->
            <div *ngIf="tokenError" class="token-error">
              <mat-icon>error_outline</mat-icon>
              <div>
                <strong>Invalid or missing reset link</strong>
                <p>This link may be invalid or expired. Please request a new one.</p>
              </div>
            </div>

            <!-- Success State -->
            <div *ngIf="resetSuccess" class="success-state">
              <mat-icon class="success-icon">check_circle</mat-icon>
              <h3>Password Reset Successfully!</h3>
              <p>Your password has been updated. You can now log in with your new password.</p>
              <button mat-raised-button color="primary" routerLink="/auth/login" class="full-width">
                Go to Login
              </button>
            </div>

            <!-- Form State -->
            <form *ngIf="!resetSuccess && !tokenError" [formGroup]="resetForm" (ngSubmit)="onSubmit()" class="reset-form">
              <div *ngIf="errorMessage" class="error-message">
                <mat-icon>error_outline</mat-icon>
                <span>{{ errorMessage }}</span>
              </div>

              <mat-form-field appearance="outline" class="full-width">
                <mat-label>New Password</mat-label>
                <input matInput [type]="hidePassword ? 'password' : 'text'" formControlName="newPassword" placeholder="Enter new password" autocomplete="new-password">
                <button mat-icon-button matSuffix (click)="hidePassword = !hidePassword" type="button">
                  <mat-icon>{{ hidePassword ? 'visibility_off' : 'visibility' }}</mat-icon>
                </button>
                <mat-error *ngIf="resetForm.get('newPassword')?.errors?.['required']">Password is required</mat-error>
                <mat-error *ngIf="resetForm.get('newPassword')?.errors?.['minlength']">Minimum 6 characters</mat-error>
                <mat-error *ngIf="resetForm.get('newPassword')?.errors?.['pattern']">Must contain uppercase, lowercase, number & special char</mat-error>
              </mat-form-field>

              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Confirm Password</mat-label>
                <input matInput [type]="hideConfirmPassword ? 'password' : 'text'" formControlName="confirmPassword" placeholder="Confirm new password" autocomplete="new-password">
                <button mat-icon-button matSuffix (click)="hideConfirmPassword = !hideConfirmPassword" type="button">
                  <mat-icon>{{ hideConfirmPassword ? 'visibility_off' : 'visibility' }}</mat-icon>
                </button>
                <mat-error *ngIf="resetForm.get('confirmPassword')?.errors?.['required']">Please confirm your password</mat-error>
                <mat-error *ngIf="resetForm.get('confirmPassword')?.errors?.['mismatch']">Passwords do not match</mat-error>
              </mat-form-field>

              <button mat-raised-button color="primary" type="submit" class="full-width submit-btn" [disabled]="isLoading">
                <mat-spinner *ngIf="isLoading" diameter="20" class="btn-spinner"></mat-spinner>
                <span *ngIf="!isLoading">Reset Password</span>
              </button>
            </form>
          </mat-card-content>
        </mat-card>
      </div>
    </div>
  `,
  styles: [`
    .reset-container {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      padding: 20px;
    }
    .reset-card-wrapper {
      width: 100%;
      max-width: 440px;
    }
    .reset-card {
      padding: 32px 24px 16px;
      border-radius: 16px;
      box-shadow: 0 8px 32px rgba(0,0,0,0.15);
    }
    .reset-header {
      text-align: center;
      display: flex;
      flex-direction: column;
      align-items: center;
      margin-bottom: 24px;
    }
    .header-icon {
      font-size: 48px;
      width: 48px;
      height: 48px;
      color: var(--primary);
      margin-bottom: 12px;
    }
    .reset-header mat-card-title {
      font-size: 24px;
      font-weight: 500;
    }
    .reset-header mat-card-subtitle {
      color: var(--text-secondary);
      margin-top: 4px;
    }
    .reset-form {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    .error-message {
      display: flex;
      align-items: center;
      gap: 8px;
      background: #fdecea;
      color: #d32f2f;
      padding: 12px 16px;
      border-radius: 8px;
      font-size: 14px;
    }
    .error-message mat-icon {
      font-size: 20px;
      width: 20px;
      height: 20px;
    }
    .token-error {
      display: flex;
      gap: 12px;
      background: #fff3e0;
      border-left: 4px solid #ff9800;
      padding: 16px;
      border-radius: 8px;
      margin-bottom: 8px;
    }
    .token-error mat-icon {
      color: #ff9800;
      font-size: 24px;
      width: 24px;
      height: 24px;
      flex-shrink: 0;
    }
    .token-error strong {
      display: block;
      margin-bottom: 4px;
    }
    .token-error p {
      font-size: 13px;
      color: var(--text-secondary);
      margin: 0;
    }
    .submit-btn {
      height: 48px;
      font-size: 16px;
      font-weight: 500;
      border-radius: 8px;
    }
    .btn-spinner {
      display: inline-block;
    }
    .success-state {
      text-align: center;
      padding: 20px 0;
    }
    .success-icon {
      font-size: 64px;
      width: 64px;
      height: 64px;
      color: #4caf50;
      margin-bottom: 16px;
    }
    .success-state h3 {
      font-size: 22px;
      font-weight: 500;
      margin-bottom: 8px;
    }
    .success-state p {
      color: var(--text-secondary);
      line-height: 1.6;
      margin-bottom: 20px;
    }
  `]
})
export class ResetPasswordComponent implements OnInit {
  private fb = inject(FormBuilder);
  private http = inject(HttpClient);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private toastr = inject(ToastrService);

  resetForm!: FormGroup;
  isLoading = false;
  resetSuccess = false;
  tokenError = false;
  errorMessage = '';
  hidePassword = true;
  hideConfirmPassword = true;
  token = '';

  ngOnInit(): void {
    this.token = this.route.snapshot.queryParamMap.get('token') || '';
    if (!this.token) {
      this.tokenError = true;
    }

    this.resetForm = this.fb.group({
      newPassword: ['', [
        Validators.required,
        Validators.minLength(6),
        Validators.pattern(/^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).*$/)
      ]],
      confirmPassword: ['', [Validators.required]]
    }, { validator: this.passwordMatchValidator });
  }

  passwordMatchValidator(form: FormGroup) {
    const password = form.get('newPassword');
    const confirm = form.get('confirmPassword');
    if (password?.value !== confirm?.value) {
      confirm?.setErrors({ mismatch: true });
    } else if (confirm?.hasError('mismatch')) {
      confirm?.setErrors(null);
    }
  }

  onSubmit(): void {
    if (this.resetForm.invalid) {
      this.resetForm.markAllAsTouched();
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';

    this.http.post<{ success: boolean; message: string }>(
      `${environment.apiUrl}/api/auth/reset-password`,
      {
        token: this.token,
        newPassword: this.resetForm.value.newPassword,
        confirmPassword: this.resetForm.value.confirmPassword
      }
    ).subscribe({
      next: () => {
        this.resetSuccess = true;
        this.isLoading = false;
        this.toastr.success('Password has been reset successfully!', 'Success');
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to reset password. The link may have expired.';
        this.isLoading = false;
      }
    });
  }
}
