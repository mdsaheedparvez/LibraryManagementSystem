import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { ApiService } from '@shared/services/api.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-user-form-dialog',
  templateUrl: './user-form-dialog.component.html',
  styleUrls: ['./user-form-dialog.component.scss'],
  standalone: false
})
export class UserFormDialogComponent implements OnInit {
  private fb = inject(FormBuilder);
  private apiService = inject(ApiService);
  private dialogRef = inject(MatDialogRef<UserFormDialogComponent>);
  private toastr = inject(ToastrService);
  data: any = inject(MAT_DIALOG_DATA);

  form!: FormGroup;
  isEdit = false;
  roles = ['ADMIN', 'LIBRARIAN', 'STUDENT'];

  ngOnInit(): void {
    this.isEdit = !!this.data?.id;
    this.form = this.fb.group({
      username: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', this.isEdit ? [] : [Validators.required, Validators.minLength(6)]],
      firstName: ['', [Validators.required]],
      lastName: ['', [Validators.required]],
      phone: [''],
      role: ['STUDENT']
    });
    if (this.isEdit) {
      this.form.patchValue(this.data);
      this.form.get('password')?.clearValidators();
    }
  }

  onSubmit(): void {
    if (this.form.invalid) return;
    const { role, ...userData } = this.form.value;

    if (this.isEdit) {
      this.apiService.updateUser(this.data.id, userData).subscribe({
        next: () => { this.toastr.success('User updated'); this.dialogRef.close(true); }
      });
    } else {
      this.apiService.createUser({ ...userData, role }).subscribe({
        next: () => { this.toastr.success('User created'); this.dialogRef.close(true); }
      });
    }
  }
}
