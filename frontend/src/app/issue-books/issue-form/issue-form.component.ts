import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '@shared/services/api.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-issue-form',
  templateUrl: './issue-form.component.html',
  styleUrls: ['./issue-form.component.scss'],
  standalone: false
})
export class IssueFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private apiService = inject(ApiService);
  private router = inject(Router);
  private toastr = inject(ToastrService);

  form!: FormGroup;
  books: any[] = [];
  students: any[] = [];
  isSubmitting = false;

  ngOnInit(): void {
    this.form = this.fb.group({
      bookId: ['', Validators.required],
      studentId: ['', Validators.required],
      notes: ['']
    });
    this.loadData();
  }

  loadData(): void {
    this.apiService.getBooks(0, 100).subscribe(res => this.books = res.content);
    this.apiService.getUsers(0, 100).subscribe(res => this.students = res.content);
  }

  onSubmit(): void {
    if (this.form.invalid) return;
    this.isSubmitting = true;
    this.apiService.issueBook(this.form.value).subscribe({
      next: () => {
        this.toastr.success('Book issued successfully');
        this.router.navigate(['/issues']);
      },
      error: () => { this.toastr.error('Failed to issue book'); this.isSubmitting = false; }
    });
  }
}
