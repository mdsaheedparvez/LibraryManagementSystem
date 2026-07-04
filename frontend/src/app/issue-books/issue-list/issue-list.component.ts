import { Component, OnInit, inject } from '@angular/core';
import { MatTableDataSource } from '@angular/material/table';
import { ApiService } from '@shared/services/api.service';
import { BookIssue } from '@shared/models/api.types';
import { ToastrService } from 'ngx-toastr';
import { Router } from '@angular/router';

@Component({
  selector: 'app-issue-list',
  templateUrl: './issue-list.component.html',
  styleUrls: ['./issue-list.component.scss'],
  standalone: false
})
export class IssueListComponent implements OnInit {
  private apiService = inject(ApiService);
  private toastr = inject(ToastrService);
  private router = inject(Router);

  displayedColumns: string[] = ['id', 'bookTitle', 'studentName', 'issueDate', 'dueDate', 'status', 'isOverdue', 'actions'];
  dataSource = new MatTableDataSource<BookIssue>([]);
  totalElements = 0;
  page = 0;
  size = 10;
  isLoading = false;

  ngOnInit(): void { this.loadIssues(); }

  loadIssues(): void {
    this.isLoading = true;
    this.apiService.getIssues(this.page, this.size).subscribe({
      next: (res) => { this.dataSource.data = res.content; this.totalElements = res.totalElements; this.isLoading = false; },
      error: () => this.isLoading = false
    });
  }

  returnBook(issueId: number): void {
    if (confirm('Return this book?')) {
      this.apiService.returnBook(issueId).subscribe({
        next: () => { this.toastr.success('Book returned'); this.loadIssues(); }
      });
    }
  }

  renewBook(issueId: number): void {
    this.apiService.renewBook(issueId).subscribe({
      next: () => { this.toastr.success('Book renewed'); this.loadIssues(); }
    });
  }

  onPageChange(event: any): void {
    this.page = event.pageIndex;
    this.size = event.pageSize;
    this.loadIssues();
  }

  newIssue(): void {
    this.router.navigate(['/issues/new']);
  }
}
