import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '@shared/services/api.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-book-form',
  templateUrl: './book-form.component.html',
  styleUrls: ['./book-form.component.scss'],
  standalone: false
})
export class BookFormComponent implements OnInit {
  private fb = inject(FormBuilder);
  private apiService = inject(ApiService);
  private router = inject(Router);
  private route = inject(ActivatedRoute);
  private toastr = inject(ToastrService);

  bookForm!: FormGroup;
  isEditMode = false;
  bookId?: number;
  isLoading = false;
  isSubmitting = false;
  authors: any[] = [];
  categories: any[] = [];
  publishers: any[] = [];

  ngOnInit(): void {
    this.bookId = this.route.snapshot.params['id'];
    this.isEditMode = !!this.bookId;

    this.bookForm = this.fb.group({
      isbn: ['', [Validators.required]],
      title: ['', [Validators.required, Validators.maxLength(255)]],
      authorId: ['', [Validators.required]],
      publisherId: ['', [Validators.required]],
      categoryId: ['', [Validators.required]],
      language: ['English', [Validators.required]],
      edition: [''],
      price: ['', [Validators.required, Validators.min(0.01)]],
      shelfNumber: [''],
      quantity: [1, [Validators.required, Validators.min(1)]],
      publicationYear: [''],
      pageCount: [''],
      description: ['']
    });

    this.loadFormData();

    if (this.isEditMode) {
      this.loadBook();
    }
  }

  loadFormData(): void {
    this.apiService.getAllAuthors().subscribe(data => this.authors = data);
    this.apiService.getAllCategories().subscribe(data => this.categories = data);
    this.apiService.getAllPublishers().subscribe(data => this.publishers = data);
  }

  loadBook(): void {
    if (!this.bookId) return;
    this.isLoading = true;
    this.apiService.getBook(this.bookId).subscribe({
      next: (book) => {
        this.bookForm.patchValue(book);
        this.isLoading = false;
      },
      error: () => this.isLoading = false
    });
  }

  onSubmit(): void {
    if (this.bookForm.invalid) return;
    this.isSubmitting = true;

    const formData = new FormData();
    Object.keys(this.bookForm.value).forEach(key => {
      formData.append(key, this.bookForm.value[key]);
    });

    const request = this.isEditMode
      ? this.apiService.updateBook(this.bookId!, formData)
      : this.apiService.createBook(formData);

    request.subscribe({
      next: () => {
        this.toastr.success(this.isEditMode ? 'Book updated' : 'Book created');
        this.router.navigate(['/books']);
      },
      error: () => {
        this.toastr.error('Operation failed');
        this.isSubmitting = false;
      }
    });
  }
}
