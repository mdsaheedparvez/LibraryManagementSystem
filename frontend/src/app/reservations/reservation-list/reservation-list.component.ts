import { Component, OnInit, inject } from '@angular/core';
import { MatTableDataSource } from '@angular/material/table';
import { ApiService } from '@shared/services/api.service';
import { ToastrService } from 'ngx-toastr';
import { Router } from '@angular/router';

@Component({
  selector: 'app-reservation-list',
  templateUrl: './reservation-list.component.html',
  styleUrls: ['./reservation-list.component.scss'],
  standalone: false
})
export class ReservationListComponent implements OnInit {
  private apiService = inject(ApiService);
  private toastr = inject(ToastrService);
  private router = inject(Router);

  displayedColumns: string[] = ['bookTitle', 'reservationDate', 'expiryDate', 'queuePosition', 'status', 'actions'];
  dataSource = new MatTableDataSource<any>([]);
  totalElements = 0;
  page = 0;
  size = 10;
  isLoading = false;

  ngOnInit(): void { this.loadReservations(); }

  loadReservations(): void {
    this.isLoading = true;
    // Placeholder - would need a proper API call
    this.isLoading = false;
  }

  cancelReservation(id: number): void {
    if (confirm('Cancel this reservation?')) {
      this.apiService.cancelReservation(id).subscribe({
        next: () => { this.toastr.success('Reservation cancelled'); this.loadReservations(); }
      });
    }
  }

  onPageChange(event: any): void {
    this.page = event.pageIndex;
    this.size = event.pageSize;
    this.loadReservations();
  }
}
