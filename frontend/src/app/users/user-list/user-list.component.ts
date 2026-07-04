import { Component, OnInit, inject } from '@angular/core';
import { MatTableDataSource } from '@angular/material/table';
import { MatDialog } from '@angular/material/dialog';
import { ApiService } from '@shared/services/api.service';
import { User } from '@shared/models/api.types';
import { ToastrService } from 'ngx-toastr';
import { UserFormDialogComponent } from '../user-form-dialog/user-form-dialog.component';

@Component({
  selector: 'app-user-list',
  templateUrl: './user-list.component.html',
  styleUrls: ['./user-list.component.scss'],
  standalone: false
})
export class UserListComponent implements OnInit {
  private apiService = inject(ApiService);
  private dialog = inject(MatDialog);
  private toastr = inject(ToastrService);

  displayedColumns: string[] = ['username', 'fullName', 'email', 'roles', 'enabled', 'lastLogin', 'actions'];
  dataSource = new MatTableDataSource<User>([]);
  totalElements = 0;
  page = 0;
  size = 10;
  isLoading = false;

  ngOnInit(): void { this.loadUsers(); }

  loadUsers(): void {
    this.isLoading = true;
    this.apiService.getUsers(this.page, this.size).subscribe({
      next: (res) => { this.dataSource.data = res.content; this.totalElements = res.totalElements; this.isLoading = false; },
      error: () => this.isLoading = false
    });
  }

  openDialog(user?: User): void {
    const dialogRef = this.dialog.open(UserFormDialogComponent, { data: user, width: '500px' });
    dialogRef.afterClosed().subscribe(result => { if (result) this.loadUsers(); });
  }

  deleteUser(id: number): void {
    if (confirm('Delete this user?')) {
      this.apiService.deleteUser(id).subscribe({
        next: () => { this.toastr.success('User deleted'); this.loadUsers(); }
      });
    }
  }

  onPageChange(event: any): void {
    this.page = event.pageIndex;
    this.size = event.pageSize;
    this.loadUsers();
  }
}
