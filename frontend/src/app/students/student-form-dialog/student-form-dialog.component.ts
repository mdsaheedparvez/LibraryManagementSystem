import { Component, Inject, OnInit, inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { ApiService } from '@shared/services/api.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-student-form-dialog',
  templateUrl: './student-form-dialog.component.html',
  styleUrls: ['./student-form-dialog.component.scss'],
  standalone: false
})
export class StudentFormDialogComponent implements OnInit {
  private fb = inject(FormBuilder);
  private apiService = inject(ApiService);
  private dialogRef = inject(MatDialogRef<StudentFormDialogComponent>);
  private toastr = inject(ToastrService);
  @Inject(MAT_DIALOG_DATA) public data: any = inject(MAT_DIALOG_DATA);

  form!: FormGroup;
  isEdit = false;

  ngOnInit(): void {
    this.isEdit = !!this.data?.id;
    this.form = this.fb.group({
      username: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', this.isEdit ? [] : [Validators.required, Validators.minLength(6)]],
      firstName: ['', [Validators.required]],
      lastName: ['', [Validators.required]],
      phone: ['']
    });
    if (this.isEdit) this.form.patchValue(this.data);
  }

  onSubmit(): void {
    if (this.form.invalid) return;
    const request = this.isEdit
      ? this.apiService.updateUser(this.data.id, this.form.value)
      : this.apiService.createUser({ ...this.form.value, role: 'STUDENT' });

    request.subscribe({
      next: () => {
        this.toastr.success(this.isEdit ? 'Student updated' : 'Student created');
        this.dialogRef.close(true);
      },
      error: () => this.toastr.error('Operation failed')
    });
  }
}
