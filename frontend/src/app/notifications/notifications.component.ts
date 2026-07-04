import { Component, OnInit, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { environment } from '@environments/environment';

interface Notification {
  id: number;
  title: string;
  message: string;
  type: string;
  isRead: boolean;
  sentAt: string;
  createdAt: string;
}

@Component({
  standalone: true,
  imports: [CommonModule, RouterModule, MatCardModule, MatIconModule, MatButtonModule, MatTooltipModule, MatProgressSpinnerModule],
  selector: 'app-notifications',
  template: `
    <div class="notifications-container">
      <div class="page-header">
        <h1>Notifications</h1>
        <button mat-raised-button color="primary" (click)="markAllAsRead()" *ngIf="notifications.length > 0 && hasUnread">
          Mark All as Read
        </button>
      </div>

      <div *ngIf="isLoading" class="loading-state">
        <mat-spinner diameter="36"></mat-spinner>
      </div>

      <div *ngIf="!isLoading && notifications.length === 0" class="empty-state">
        <mat-icon>notifications_none</mat-icon>
        <p>No notifications yet</p>
      </div>

      <mat-card *ngFor="let notif of notifications" class="notif-card" [class.unread]="!notif.isRead">
        <mat-card-content>
          <div class="notif-header">
            <mat-icon class="notif-icon" [ngClass]="getIconClass(notif.type)">
              {{ getIcon(notif.type) }}
            </mat-icon>
            <div class="notif-info">
              <strong>{{ notif.title }}</strong>
              <p>{{ notif.message }}</p>
              <small>{{ notif.sentAt | date:'medium' }}</small>
            </div>
            <button mat-icon-button *ngIf="!notif.isRead" (click)="markAsRead(notif.id)" matTooltip="Mark as read">
              <mat-icon>mark_email_read</mat-icon>
            </button>
          </div>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .notifications-container {
      max-width: 800px;
      margin: 0 auto;
    }
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;
    }
    .page-header h1 {
      font-size: 28px;
      font-weight: 500;
      margin: 0;
    }
    .loading-state {
      display: flex;
      justify-content: center;
      padding: 48px;
    }
    .empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 12px;
      padding: 48px;
      color: var(--text-secondary);
    }
    .empty-state mat-icon {
      font-size: 48px;
      width: 48px;
      height: 48px;
    }
    .notif-card {
      margin-bottom: 8px;
      border-radius: 8px;
      transition: background 0.2s;
    }
    .notif-card.unread {
      border-left: 3px solid var(--primary);
      background: #f5f7ff;
    }
    .notif-header {
      display: flex;
      gap: 12px;
      align-items: flex-start;
    }
    .notif-icon {
      font-size: 24px;
      width: 24px;
      height: 24px;
      margin-top: 2px;
    }
    .notif-icon.due-date { color: #ff9800; }
    .notif-icon.available { color: #4caf50; }
    .notif-icon.fine { color: #f44336; }
    .notif-icon.reservation { color: #9c27b0; }
    .notif-icon.general { color: #2196f3; }
    .notif-info {
      flex: 1;
    }
    .notif-info strong {
      display: block;
      margin-bottom: 4px;
    }
    .notif-info p {
      font-size: 14px;
      color: var(--text-secondary);
      margin: 0 0 4px;
    }
    .notif-info small {
      font-size: 12px;
      color: #999;
    }
  `]
})
export class NotificationsComponent implements OnInit {
  private http = inject(HttpClient);

  notifications: Notification[] = [];
  isLoading = true;
  hasUnread = false;

  ngOnInit(): void {
    this.loadNotifications();
  }

  loadNotifications(): void {
    this.http.get<any>(`${environment.apiUrl}/api/notifications?page=0&size=20`)
      .subscribe({
        next: (response) => {
          const page = response.data || response;
          this.notifications = page.content || page;
          this.hasUnread = this.notifications.some(n => !n.isRead);
          this.isLoading = false;
        },
        error: () => {
          this.isLoading = false;
        }
      });
  }

  getIcon(type: string): string {
    const icons: Record<string, string> = {
      'DUE_DATE_REMINDER': 'event',
      'BOOK_AVAILABLE': 'check_circle',
      'FINE_NOTICE': 'payments',
      'RESERVATION_CONFIRMATION': 'bookmark',
      'GENERAL': 'notifications'
    };
    return icons[type] || 'notifications';
  }

  getIconClass(type: string): string {
    const classes: Record<string, string> = {
      'DUE_DATE_REMINDER': 'due-date',
      'BOOK_AVAILABLE': 'available',
      'FINE_NOTICE': 'fine',
      'RESERVATION_CONFIRMATION': 'reservation',
      'GENERAL': 'general'
    };
    return classes[type] || 'general';
  }

  markAsRead(id: number): void {
    this.http.put(`${environment.apiUrl}/api/notifications/${id}/read`, {})
      .subscribe(() => {
        const notif = this.notifications.find(n => n.id === id);
        if (notif) {
          notif.isRead = true;
          this.hasUnread = this.notifications.some(n => !n.isRead);
        }
      });
  }

  markAllAsRead(): void {
    this.http.put(`${environment.apiUrl}/api/notifications/read-all`, {})
      .subscribe(() => {
        this.notifications.forEach(n => n.isRead = true);
        this.hasUnread = false;
      });
  }
}
