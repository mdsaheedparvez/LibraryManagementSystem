import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatDialogRef, MAT_DIALOG_DATA } from '@angular/material/dialog';
import { ApiService } from '@shared/services/api.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-publisher-form-dialog',
  templateUrl: './publisher-form-dialog.component.html',
  styleUrls: ['./publisher-form-dialog.component.scss'],
  standalone: false
})
export class PublisherFormDialogComponent implements OnInit {
  private fb = inject(FormBuilder);
  private apiService = inject(ApiService);
  private dialogRef = inject(MatDialogRef<PublisherFormDialogComponent>);
  private toastr = inject(ToastrService);
  data: any = inject(MAT_DIALOG_DATA);

  form!: FormGroup;
  isEdit = false;

  ngOnInit(): void {
    this.isEdit = !!this.data?.id;
    this.form = this.fb.group({
      name: ['', Validators.required],
      address: [''],
      city: [''],
      country: [''],
      phone: [''],
      email: [''],
      website: ['']
    });
    if (this.isEdit) this.form.patchValue(this.data);
  }

  onSubmit(): void {
    if (this.form.invalid) return;
    const request = this.isEdit
      ? this.apiService.updatePublisher(this.data.id, this.form.value)
      : this.apiService.createPublisher(this.form.value);

    request.subscribe({
      next: () => {
        this.toastr.success(this.isEdit ? 'Publisher updated' : 'Publisher created');
        this.dialogRef.close(true);
      }
    });
  }
}
