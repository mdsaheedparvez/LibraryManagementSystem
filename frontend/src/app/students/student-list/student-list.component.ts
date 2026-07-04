import { Component, OnInit, inject } from '@angular/core';
import { MatTableDataSource } from '@angular/material/table';
import { ApiService } from '@shared/services/api.service';
import { User } from '@shared/models/api.types';
import { ToastrService } from 'ngx-toastr';
import { FormControl } from '@angular/forms';
import { debounceTime, distinctUntilChanged } from 'rxjs';

@Component({
  selector: 'app-student-list',
  templateUrl: './student-list.component.html',
  styleUrls: ['./student-list.component.scss'],
  standalone: false
})
export class StudentListComponent implements OnInit {
  private apiService = inject(ApiService);
  private toastr = inject(ToastrService);

  displayedColumns: string[] = ['fullName', 'username', 'email', 'phone', 'enabled', 'lastLogin', 'actions'];
  dataSource = new MatTableDataSource<User>([]);
  totalElements = 0;
  page = 0;
  size = 10;
  isLoading = false;
  searchControl = new FormControl('');

  ngOnInit(): void {
    this.loadStudents();
    this.searchControl.valueChanges.pipe(debounceTime(400), distinctUntilChanged())
      .subscribe(q => q ? this.searchStudents(q) : this.loadStudents());
  }

  loadStudents(): void {
    this.isLoading = true;
    // Load users with STUDENT role
    this.apiService.getUsers(this.page, this.size).subscribe({
      next: (res) => {
        this.dataSource.data = res.content;
        this.totalElements = res.totalElements;
        this.isLoading = false;
      },
      error: () => this.isLoading = false
    });
  }

  searchStudents(query: string): void {
    this.isLoading = true;
    this.apiService.getUsers(this.page, this.size).subscribe({
      next: (res) => { this.dataSource.data = res.content; this.isLoading = false; },
      error: () => this.isLoading = false
    });
  }

  onPageChange(event: any): void {
    this.page = event.pageIndex;
    this.size = event.pageSize;
    this.loadStudents();
  }

  deleteStudent(id: number): void {
    if (confirm('Delete this student?')) {
      this.apiService.deleteUser(id).subscribe({
        next: () => { this.toastr.success('Student deleted'); this.loadStudents(); }
      });
    }
  }
}
