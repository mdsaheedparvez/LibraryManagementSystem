import { Component, OnInit, inject } from '@angular/core';
import { MatTableDataSource } from '@angular/material/table';
import { MatDialog } from '@angular/material/dialog';
import { ApiService } from '@shared/services/api.service';
import { Author } from '@shared/models/api.types';
import { ToastrService } from 'ngx-toastr';
import { FormControl } from '@angular/forms';
import { debounceTime, distinctUntilChanged } from 'rxjs';
import { AuthorFormDialogComponent } from '../author-form-dialog/author-form-dialog.component';

@Component({
  selector: 'app-author-list',
  templateUrl: './author-list.component.html',
  styleUrls: ['./author-list.component.scss'],
  standalone: false
})
export class AuthorListComponent implements OnInit {
  private apiService = inject(ApiService);
  private dialog = inject(MatDialog);
  private toastr = inject(ToastrService);

  displayedColumns: string[] = ['name', 'nationality', 'email', 'phone', 'actions'];
  dataSource = new MatTableDataSource<Author>([]);
  totalElements = 0;
  page = 0;
  size = 10;
  isLoading = false;
  searchControl = new FormControl('');

  ngOnInit(): void {
    this.loadAuthors();
  }

  loadAuthors(): void {
    this.isLoading = true;
    this.apiService.getAuthors(this.page, this.size).subscribe({
      next: (res) => { this.dataSource.data = res.content; this.totalElements = res.totalElements; this.isLoading = false; },
      error: () => this.isLoading = false
    });
  }

  openDialog(author?: Author): void {
    const dialogRef = this.dialog.open(AuthorFormDialogComponent, { data: author, width: '500px' });
    dialogRef.afterClosed().subscribe(result => { if (result) this.loadAuthors(); });
  }

  deleteAuthor(id: number): void {
    if (confirm('Delete this author?')) {
      this.apiService.deleteAuthor(id).subscribe({
        next: () => { this.toastr.success('Author deleted'); this.loadAuthors(); }
      });
    }
  }

  onPageChange(event: any): void {
    this.page = event.pageIndex;
    this.size = event.pageSize;
    this.loadAuthors();
  }
}
