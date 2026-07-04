import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatGridListModule } from '@angular/material/grid-list';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { environment } from '@environments/environment';
import { DashboardData } from '@shared/models/api.types';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule, RouterModule,
    MatCardModule, MatIconModule, MatGridListModule, MatProgressSpinnerModule
  ],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  private http = inject(HttpClient);

  dashboardData: DashboardData | null = null;
  isLoading = true;
  error = '';

  statCards = [
    { label: 'Total Books', icon: 'library_books', color: '#3f51b5', key: 'totalBooks' as const },
    { label: 'Available', icon: 'check_circle', color: '#4caf50', key: 'availableBooks' as const },
    { label: 'Issued', icon: 'swap_horiz', color: '#ff9800', key: 'issuedBooks' as const },
    { label: 'Overdue', icon: 'warning', color: '#f44336', key: 'overdueBooks' as const },
    { label: 'Reserved', icon: 'bookmark', color: '#9c27b0', key: 'reservedBooks' as const },
    { label: 'Students', icon: 'school', color: '#2196f3', key: 'totalStudents' as const },
    { label: 'Librarians', icon: 'badge', color: '#607d8b', key: 'totalLibrarians' as const },
    { label: 'Fine Collected', icon: 'payments', color: '#e91e63', key: 'fineCollected' as const, isCurrency: true }
  ];

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.http.get<any>(`${environment.apiUrl}/api/dashboard`)
      .subscribe({
        next: (response) => {
          this.dashboardData = response.data;
          this.isLoading = false;
        },
        error: (err) => {
          this.error = 'Failed to load dashboard data';
          this.isLoading = false;
        }
      });
  }

  getStatValue(key: string): number | string {
    if (!this.dashboardData) return 0;
    const value = (this.dashboardData as any)[key];
    if (key === 'fineCollected') {
      return `$${Number(value).toFixed(2)}`;
    }
    return value ?? 0;
  }
}
