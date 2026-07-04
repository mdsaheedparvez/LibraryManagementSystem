import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AuthService, UserResponse, ChangePasswordRequest } from '@app/auth/auth.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-profile',
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss'],
  standalone: false
})
export class ProfileComponent implements OnInit {
  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private toastr = inject(ToastrService);

  user = signal<UserResponse | null>(null);
  profileForm!: FormGroup;
  passwordForm!: FormGroup;
  isLoading = false;
  hideCurrentPassword = true;
  hideNewPassword = true;
  hideConfirmPassword = true;

  ngOnInit(): void {
    this.profileForm = this.fb.group({
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      phone: ['']
    });

    this.passwordForm = this.fb.group({
      currentPassword: ['', Validators.required],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', Validators.required]
    });

    this.loadProfile();
  }

  loadProfile(): void {
    this.authService.getProfile().subscribe({
      next: (user) => {
        this.user.set(user);
        this.profileForm.patchValue(user);
      }
    });
  }

  updateProfile(): void {
    if (this.profileForm.invalid) return;
    this.isLoading = true;
    this.authService.updateProfile(this.user()!.id, this.profileForm.value).subscribe({
      next: () => {
        this.toastr.success('Profile updated');
        this.isLoading = false;
      },
      error: () => this.isLoading = false
    });
  }

  changePassword(): void {
    if (this.passwordForm.invalid) return;
    const request: ChangePasswordRequest = this.passwordForm.value;
    if (request.newPassword !== request.confirmPassword) {
      this.toastr.error('Passwords do not match');
      return;
    }
    this.isLoading = true;
    this.authService.changePassword(request).subscribe({
      next: () => {
        this.passwordForm.reset();
        this.isLoading = false;
      },
      error: () => this.isLoading = false
    });
  }
}
