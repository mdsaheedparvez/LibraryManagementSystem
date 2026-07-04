import { Component, OnInit, inject } from '@angular/core';
import { MatTableDataSource } from '@angular/material/table';
import { MatDialog } from '@angular/material/dialog';
import { ApiService } from '@shared/services/api.service';
import { Category } from '@shared/models/api.types';
import { ToastrService } from 'ngx-toastr';
import { CategoryFormDialogComponent } from '../category-form-dialog/category-form-dialog.component';

@Component({
  selector: 'app-category-list',
  templateUrl: './category-list.component.html',
  styleUrls: ['./category-list.component.scss'],
  standalone: false
})
export class CategoryListComponent implements OnInit {
  private apiService = inject(ApiService);
  private dialog = inject(MatDialog);
  private toastr = inject(ToastrService);

  displayedColumns: string[] = ['name', 'description', 'actions'];
  dataSource = new MatTableDataSource<Category>([]);
  totalElements = 0;
  page = 0;
  size = 10;
  isLoading = false;

  ngOnInit(): void { this.loadCategories(); }

  loadCategories(): void {
    this.isLoading = true;
    this.apiService.getCategories(this.page, this.size).subscribe({
      next: (res) => { this.dataSource.data = res.content; this.totalElements = res.totalElements; this.isLoading = false; },
      error: () => this.isLoading = false
    });
  }

  openDialog(category?: Category): void {
    const dialogRef = this.dialog.open(CategoryFormDialogComponent, { data: category, width: '500px' });
    dialogRef.afterClosed().subscribe(result => { if (result) this.loadCategories(); });
  }

  deleteCategory(id: number): void {
    if (confirm('Delete this category?')) {
      this.apiService.deleteCategory(id).subscribe({
        next: () => { this.toastr.success('Category deleted'); this.loadCategories(); }
      });
    }
  }

  onPageChange(event: any): void {
    this.page = event.pageIndex;
    this.size = event.pageSize;
    this.loadCategories();
  }
}
