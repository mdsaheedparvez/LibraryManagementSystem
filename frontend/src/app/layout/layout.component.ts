import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, Router, NavigationEnd } from '@angular/router';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatBadgeModule } from '@angular/material/badge';
import { MatMenuModule } from '@angular/material/menu';
import { MatDividerModule } from '@angular/material/divider';
import { MatTooltipModule } from '@angular/material/tooltip';
import { filter } from 'rxjs';
import { AuthService } from '../auth/auth.service';

interface NavItem {
  label: string;
  icon: string;
  route: string;
  roles?: string[];
  exactMatch?: boolean;
}

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [
    CommonModule, RouterModule,
    MatSidenavModule, MatListModule, MatIconModule, MatButtonModule,
    MatToolbarModule, MatBadgeModule, MatMenuModule, MatDividerModule,
    MatTooltipModule
  ],
  template: `
    <mat-sidenav-container class="sidenav-container">
      <mat-sidenav
        #drawer
        class="sidenav"
        [ngClass]="{'collapsed': isCollapsed()}"
        [mode]="isMobile() ? 'over' : 'side'"
        [opened]="!isMobile()"
        [fixedInViewport]="true"
        fixedTopGap="0">
        <div class="sidenav-header">
          <mat-icon class="sidenav-logo">menu_book</mat-icon>
          <span class="sidenav-title" *ngIf="!isCollapsed()">LibraryMS</span>
          <button mat-icon-button class="collapse-btn" (click)="toggleCollapse()" matTooltip="Toggle sidebar">
            <mat-icon>{{ isCollapsed() ? 'chevron_right' : 'chevron_left' }}</mat-icon>
          </button>
        </div>
        <mat-divider></mat-divider>
        <div class="sidenav-user-info" *ngIf="currentUser()">
          <div class="user-avatar">{{ getInitials() }}</div>
          <div class="user-details" *ngIf="!isCollapsed()">
            <span class="user-name">{{ currentUser()?.fullName || currentUser()?.username }}</span>
            <span class="user-role">{{ getPrimaryRole() }}</span>
          </div>
        </div>
        <mat-divider></mat-divider>
        <mat-nav-list class="nav-list">
          <ng-container *ngFor="let item of navItems">
            <a
              mat-list-item
              *ngIf="isNavItemVisible(item)"
              [routerLink]="item.route"
              routerLinkActive="active-link"
              [routerLinkActiveOptions]="{ exact: item.exactMatch ?? false }"
              class="nav-item"
              [matTooltip]="isCollapsed() ? item.label : ''"
              matTooltipPosition="right">
              <mat-icon matListItemIcon>{{ item.icon }}</mat-icon>
              <span matListItemTitle *ngIf="!isCollapsed()">{{ item.label }}</span>
            </a>
          </ng-container>
        </mat-nav-list>
      </mat-sidenav>

      <mat-sidenav-content class="sidenav-content">
        <mat-toolbar class="header-toolbar" color="primary">
          <button mat-icon-button (click)="drawer.toggle()" class="menu-btn">
            <mat-icon>menu</mat-icon>
          </button>
          <span class="toolbar-title">{{ pageTitle() }}</span>
          <span class="toolbar-spacer"></span>

          <button mat-icon-button [matBadge]="unreadCount" matBadgeColor="warn" class="notif-btn"
                  routerLink="/notifications" matTooltip="Notifications">
            <mat-icon>notifications</mat-icon>
          </button>

          <button mat-icon-button [matMenuTriggerFor]="userMenu" class="user-btn" matTooltip="Account">
            <mat-icon>account_circle</mat-icon>
          </button>
          <mat-menu #userMenu="matMenu" xPosition="before" class="user-menu">
            <div class="menu-user-header">
              <strong>{{ currentUser()?.fullName || currentUser()?.username }}</strong>
              <small>{{ currentUser()?.email }}</small>
            </div>
            <mat-divider></mat-divider>
            <button mat-menu-item routerLink="/profile">
              <mat-icon>person</mat-icon>
              <span>Profile</span>
            </button>
            <button mat-menu-item routerLink="/settings">
              <mat-icon>settings</mat-icon>
              <span>Settings</span>
            </button>
            <mat-divider></mat-divider>
            <button mat-menu-item (click)="logout()" class="logout-item">
              <mat-icon color="warn">logout</mat-icon>
              <span>Logout</span>
            </button>
          </mat-menu>
        </mat-toolbar>

        <div class="content-wrapper">
          <router-outlet></router-outlet>
        </div>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: [`
    .sidenav-container {
      height: 100vh;
      background: var(--background);
    }

    .sidenav {
      width: var(--sidebar-width, 260px);
      background: #1a1a2e;
      color: #e0e0e0;
      border: none;
      transition: width 0.3s ease;
      overflow-x: hidden;

      &.collapsed {
        width: 64px;
      }

      &.mat-drawer-side {
        border-right: none;
      }
    }

    .sidenav-header {
      display: flex;
      align-items: center;
      padding: 16px 12px;
      gap: 8px;
      min-height: 64px;

      .sidenav-logo {
        font-size: 32px;
        width: 32px;
        height: 32px;
        color: #7c4dff;
        flex-shrink: 0;
      }

      .sidenav-title {
        font-size: 20px;
        font-weight: 600;
        letter-spacing: 0.5px;
        white-space: nowrap;
        overflow: hidden;
      }

      .collapse-btn {
        margin-left: auto;
        color: rgba(255,255,255,0.6);
        transition: transform 0.3s ease;

        &:hover {
          color: #fff;
        }
      }
    }

    .sidenav-user-info {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 16px;

      .user-avatar {
        width: 40px;
        height: 40px;
        border-radius: 50%;
        background: linear-gradient(135deg, #7c4dff, #448aff);
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 16px;
        font-weight: 600;
        color: white;
        flex-shrink: 0;
      }

      .user-details {
        overflow: hidden;

        .user-name {
          font-size: 14px;
          font-weight: 500;
          display: block;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .user-role {
          font-size: 11px;
          color: rgba(255,255,255,0.5);
          text-transform: uppercase;
          letter-spacing: 0.5px;
        }
      }
    }

    .nav-list {
      padding: 8px;

      .nav-item {
        border-radius: 8px;
        margin-bottom: 2px;
        color: rgba(255,255,255,0.7);
        transition: all 0.2s ease;

        &:hover {
          background: rgba(124, 77, 255, 0.15);
          color: #fff;
        }

        &.active-link {
          background: linear-gradient(135deg, rgba(124, 77, 255, 0.25), rgba(68, 130, 255, 0.15));
          color: #b388ff;

          .mat-icon {
            color: #b388ff;
          }
        }

        .mat-icon {
          color: rgba(255,255,255,0.5);
          margin-right: 8px;
        }
      }
    }

    .sidenav-content {
      display: flex;
      flex-direction: column;
    }

    .header-toolbar {
      position: sticky;
      top: 0;
      z-index: 100;
      background: white !important;
      color: var(--text-primary) !important;
      box-shadow: 0 2px 8px rgba(0,0,0,0.08);
      height: var(--header-height, 64px);

      .menu-btn {
        margin-right: 8px;
        color: var(--text-secondary);
      }

      .toolbar-title {
        font-size: 18px;
        font-weight: 500;
        color: var(--text-primary);
      }

      .toolbar-spacer {
        flex: 1 1 auto;
      }

      .notif-btn, .user-btn {
        color: var(--text-secondary);
      }
    }

    .content-wrapper {
      padding: 24px;
      flex: 1;
      overflow-y: auto;
      background: var(--background);
      min-height: calc(100vh - var(--header-height, 64px));
    }

    .user-menu {
      .menu-user-header {
        padding: 12px 16px;
        line-height: 1.4;

        strong {
          display: block;
          font-size: 14px;
        }

        small {
          color: var(--text-secondary);
          font-size: 12px;
        }
      }

      .logout-item {
        color: var(--warn);
      }
    }

    @media (max-width: 768px) {
      .content-wrapper {
        padding: 16px;
      }
    }
  `]
})
export class LayoutComponent implements OnInit {
  private authService = inject(AuthService);
  private router = inject(Router);

  currentUser = signal<any>(null);
  isMobile = signal(false);
  isCollapsed = signal(false);
  unreadCount = 0;
  pageTitle = signal('Dashboard');

  readonly navItems: NavItem[] = [
    { label: 'Dashboard', icon: 'dashboard', route: '/dashboard', exactMatch: true },
    { label: 'Books', icon: 'library_books', route: '/books' },
    { label: 'Authors', icon: 'person', route: '/authors', roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] },
    { label: 'Categories', icon: 'category', route: '/categories', roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] },
    { label: 'Publishers', icon: 'business', route: '/publishers', roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] },
    { label: 'Issue Books', icon: 'swap_horiz', route: '/issues', roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] },
    { label: 'Reservations', icon: 'bookmark', route: '/reservations' },
    { label: 'Students', icon: 'school', route: '/students', roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] },
    { label: 'Reports', icon: 'bar_chart', route: '/reports', roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] },
    { label: 'Users', icon: 'people', route: '/users', roles: ['ROLE_ADMIN'] },
  ];

  ngOnInit(): void {
    this.authService.currentUser$.subscribe(user => {
      this.currentUser.set(user);
    });

    this.checkScreenSize();
    window.addEventListener('resize', () => this.checkScreenSize());

    // Listen to route changes for title
    this.router.events.pipe(
      filter(event => event instanceof NavigationEnd)
    ).subscribe(() => {
      const url = this.router.url;
      const item = this.navItems.find(n => url.startsWith(n.route));
      this.pageTitle.set(item?.label || 'Library Management');
    });
  }

  private checkScreenSize(): void {
    this.isMobile.set(window.innerWidth < 768);
  }

  toggleCollapse(): void {
    this.isCollapsed.update(v => !v);
  }

  getInitials(): string {
    const user = this.currentUser();
    if (!user) return '?';
    if (user.firstName && user.lastName) {
      return (user.firstName[0] + user.lastName[0]).toUpperCase();
    }
    return user.username?.charAt(0).toUpperCase() || '?';
  }

  getPrimaryRole(): string {
    const user = this.currentUser();
    if (!user?.roles?.length) return 'User';
    const role = user.roles[0].replace('ROLE_', '');
    return role.charAt(0) + role.slice(1).toLowerCase();
  }

  isNavItemVisible(item: NavItem): boolean {
    if (!item.roles) return true;
    const user = this.currentUser();
    if (!user?.roles) return false;
    return item.roles.some(r => user.roles.includes(r));
  }

  logout(): void {
    this.authService.logout();
  }
}
