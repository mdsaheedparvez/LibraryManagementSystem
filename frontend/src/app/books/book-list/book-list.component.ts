import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FormControl, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged, Subject, Subscription } from 'rxjs';
import { MatTableDataSource } from '@angular/material/table';
import { Book } from '@shared/models/api.types';
import { ApiService } from '@shared/services/api.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-book-list',
  templateUrl: './book-list.component.html',
  styleUrls: ['./book-list.component.scss'],
  standalone: false
})
export class BookListComponent implements OnInit {
  private apiService = inject(ApiService);
  private router = inject(Router);
  private toastr = inject(ToastrService);

  displayedColumns: string[] = ['title', 'isbn', 'authorName', 'categoryName', 'availableCopies', 'quantity', 'price', 'actions'];
  dataSource = new MatTableDataSource<Book>([]);
  totalElements = 0;
  totalPages = 0;
  page = 0;
  size = 10;
  sortBy = 'createdAt';
  sortDir = 'desc';
  isLoading = false;
  searchControl = new FormControl('');

  ngOnInit(): void {
    this.loadBooks();
    this.searchControl.valueChanges.pipe(
      debounceTime(400),
      distinctUntilChanged()
    ).subscribe(query => {
      if (query) {
        this.searchBooks(query);
      } else {
        this.loadBooks();
      }
    });
  }

  loadBooks(): void {
    this.isLoading = true;
    this.apiService.getBooks(this.page, this.size, this.sortBy, this.sortDir).subscribe({
      next: (response) => {
        this.dataSource.data = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
        this.isLoading = false;
      },
      error: () => this.isLoading = false
    });
  }

  searchBooks(query: string): void {
    this.isLoading = true;
    this.apiService.searchBooks(query, this.page, this.size).subscribe({
      next: (response) => {
        this.dataSource.data = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
        this.isLoading = false;
      },
      error: () => this.isLoading = false
    });
  }

  onPageChange(event: any): void {
    this.page = event.pageIndex;
    this.size = event.pageSize;
    this.loadBooks();
  }

  onSortChange(event: any): void {
    this.sortBy = event.active;
    this.sortDir = event.direction || 'asc';
    this.loadBooks();
  }

  viewBook(id: number): void {
    this.router.navigate(['/books', id]);
  }

  editBook(id: number): void {
    this.router.navigate(['/books', id, 'edit']);
  }

  deleteBook(id: number): void {
    if (confirm('Are you sure you want to delete this book?')) {
      this.apiService.deleteBook(id).subscribe({
        next: () => {
          this.toastr.success('Book deleted successfully');
          this.loadBooks();
        },
        error: () => this.toastr.error('Failed to delete book')
      });
    }
  }

  addBook(): void {
    this.router.navigate(['/books/new']);
  }
}
