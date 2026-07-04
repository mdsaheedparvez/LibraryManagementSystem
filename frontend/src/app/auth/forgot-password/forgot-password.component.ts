import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { MatCardModule } from '@angular/material/card';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { environment } from '@environments/environment';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterModule,
    MatCardModule, MatInputModule, MatButtonModule, MatIconModule, MatProgressSpinnerModule
  ],
  template: `
    <div class="forgot-container">
      <div class="forgot-card-wrapper">
        <mat-card class="forgot-card">
          <mat-card-header class="forgot-header">
            <mat-icon class="header-icon">lock_reset</mat-icon>
            <mat-card-title>Reset Password</mat-card-title>
            <mat-card-subtitle *ngIf="!emailSent">
              Enter your email address and we'll send you a reset link
            </mat-card-subtitle>
          </mat-card-header>

          <mat-card-content>
            <!-- Success State -->
            <div *ngIf="emailSent" class="success-state">
              <mat-icon class="success-icon">check_circle</mat-icon>
              <h3>Check Your Email</h3>
              <p>If an account exists with <strong>{{ submittedEmail }}</strong>, we've sent a password reset link.</p>
              <p class="hint">The link expires in 24 hours. Please check your spam folder if you don't see it.</p>
            </div>

            <!-- Form State -->
            <form *ngIf="!emailSent" [formGroup]="forgotForm" (ngSubmit)="onSubmit()" class="forgot-form">
              <div *ngIf="errorMessage" class="error-message">
                <mat-icon>error_outline</mat-icon>
                <span>{{ errorMessage }}</span>
              </div>

              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Email Address</mat-label>
                <input matInput type="email" formControlName="email" placeholder="Enter your registered email" autocomplete="email">
                <mat-icon matSuffix>email</mat-icon>
                <mat-error *ngIf="forgotForm.get('email')?.hasError('required')">Email is required</mat-error>
                <mat-error *ngIf="forgotForm.get('email')?.hasError('email')">Please enter a valid email</mat-error>
              </mat-form-field>

              <button mat-raised-button color="primary" type="submit" class="full-width submit-btn" [disabled]="isLoading">
                <mat-spinner *ngIf="isLoading" diameter="20" class="btn-spinner"></mat-spinner>
                <span *ngIf="!isLoading">Send Reset Link</span>
              </button>
            </form>
          </mat-card-content>

          <mat-card-actions class="forgot-actions" align="end">
            <span>Remember your password?</span>
            <a mat-button color="primary" routerLink="/auth/login">Back to Login</a>
          </mat-card-actions>
        </mat-card>
      </div>
    </div>
  `,
  styles: [`
    .forgot-container {
      min-height: 100vh;
      display: flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      padding: 20px;
    }
    .forgot-card-wrapper {
      width: 100%;
      max-width: 440px;
    }
    .forgot-card {
      padding: 32px 24px 16px;
      border-radius: 16px;
      box-shadow: 0 8px 32px rgba(0,0,0,0.15);
    }
    .forgot-header {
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
    .forgot-header mat-card-title {
      font-size: 24px;
      font-weight: 500;
    }
    .forgot-header mat-card-subtitle {
      color: var(--text-secondary);
      margin-top: 4px;
    }
    .forgot-form {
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
    }
    .success-state .hint {
      font-size: 13px;
      margin-top: 12px;
      background: #fff8e1;
      border-radius: 8px;
      padding: 12px;
    }
    .forgot-actions {
      padding: 16px 0;
      justify-content: center;
      gap: 8px;
      flex-wrap: wrap;
    }
    .forgot-actions span {
      font-size: 14px;
      color: var(--text-secondary);
    }
  `]
})
export class ForgotPasswordComponent {
  private fb = inject(FormBuilder);
  private http = inject(HttpClient);

  forgotForm!: FormGroup;
  isLoading = false;
  emailSent = false;
  submittedEmail = '';
  errorMessage = '';

  ngOnInit(): void {
    this.forgotForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]]
    });
  }

  onSubmit(): void {
    if (this.forgotForm.invalid) {
      this.forgotForm.markAllAsTouched();
      return;
    }

    this.isLoading = true;
    this.errorMessage = '';
    this.submittedEmail = this.forgotForm.value.email;

    this.http.post<{ success: boolean; message: string }>(
      `${environment.apiUrl}/api/auth/forgot-password`,
      { email: this.submittedEmail }
    ).subscribe({
      next: () => {
        this.emailSent = true;
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMessage = err.error?.message || 'Failed to send reset link. Please try again.';
        this.isLoading = false;
      }
    });
  }
}
