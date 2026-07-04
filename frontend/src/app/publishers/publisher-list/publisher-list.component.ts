import { Component, OnInit, inject } from '@angular/core';
import { MatTableDataSource } from '@angular/material/table';
import { MatDialog } from '@angular/material/dialog';
import { ApiService } from '@shared/services/api.service';
import { Publisher } from '@shared/models/api.types';
import { ToastrService } from 'ngx-toastr';
import { PublisherFormDialogComponent } from '../publisher-form-dialog/publisher-form-dialog.component';

@Component({
  selector: 'app-publisher-list',
  templateUrl: './publisher-list.component.html',
  styleUrls: ['./publisher-list.component.scss'],
  standalone: false
})
export class PublisherListComponent implements OnInit {
  private apiService = inject(ApiService);
  private dialog = inject(MatDialog);
  private toastr = inject(ToastrService);

  displayedColumns: string[] = ['name', 'city', 'country', 'email', 'phone', 'actions'];
  dataSource = new MatTableDataSource<Publisher>([]);
  totalElements = 0;
  page = 0;
  size = 10;
  isLoading = false;

  ngOnInit(): void { this.loadPublishers(); }

  loadPublishers(): void {
    this.isLoading = true;
    this.apiService.getPublishers(this.page, this.size).subscribe({
      next: (res) => { this.dataSource.data = res.content; this.totalElements = res.totalElements; this.isLoading = false; },
      error: () => this.isLoading = false
    });
  }

  openDialog(publisher?: Publisher): void {
    const dialogRef = this.dialog.open(PublisherFormDialogComponent, { data: publisher, width: '500px' });
    dialogRef.afterClosed().subscribe(result => { if (result) this.loadPublishers(); });
  }

  deletePublisher(id: number): void {
    if (confirm('Delete this publisher?')) {
      this.apiService.deletePublisher(id).subscribe({
        next: () => { this.toastr.success('Publisher deleted'); this.loadPublishers(); }
      });
    }
  }

  onPageChange(event: any): void {
    this.page = event.pageIndex;
    this.size = event.pageSize;
    this.loadPublishers();
  }
}
