import { Routes } from '@angular/router';
import { AuthGuard } from './auth/auth.guard';
import { RoleGuard } from './auth/role.guard';
import { LayoutComponent } from './layout/layout.component';

export const routes: Routes = [
  {
    path: '',
    redirectTo: '/auth/login',
    pathMatch: 'full'
  },
  {
    path: 'auth',
    loadChildren: () => import('./auth/auth.module').then(m => m.AuthModule)
  },
  {
    path: '',
    component: LayoutComponent,
    canActivate: [AuthGuard],
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./dashboard/dashboard.component').then(m => m.DashboardComponent)
      },
      {
        path: 'books',
        loadChildren: () => import('./books/books.module').then(m => m.BooksModule)
      },
      {
        path: 'authors',
        loadChildren: () => import('./authors/authors.module').then(m => m.AuthorsModule),
        canActivateChild: [RoleGuard],
        data: { roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] }
      },
      {
        path: 'categories',
        loadChildren: () => import('./categories/categories.module').then(m => m.CategoriesModule),
        canActivateChild: [RoleGuard],
        data: { roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] }
      },
      {
        path: 'publishers',
        loadChildren: () => import('./publishers/publishers.module').then(m => m.PublishersModule),
        canActivateChild: [RoleGuard],
        data: { roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] }
      },
      {
        path: 'students',
        loadChildren: () => import('./students/students.module').then(m => m.StudentsModule),
        canActivateChild: [RoleGuard],
        data: { roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] }
      },
      {
        path: 'issues',
        loadChildren: () => import('./issue-books/issue-books.module').then(m => m.IssueBooksModule),
        canActivateChild: [RoleGuard],
        data: { roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] }
      },
      {
        path: 'reservations',
        loadChildren: () => import('./reservations/reservations.module').then(m => m.ReservationsModule)
      },
      {
        path: 'reports',
        loadChildren: () => import('./reports/reports.module').then(m => m.ReportsModule),
        canActivateChild: [RoleGuard],
        data: { roles: ['ROLE_ADMIN', 'ROLE_LIBRARIAN'] }
      },
      {
        path: 'profile',
        loadChildren: () => import('./settings/settings.module').then(m => m.SettingsModule)
      },
      {
        path: 'users',
        loadChildren: () => import('./users/users.module').then(m => m.UsersModule),
        canActivateChild: [RoleGuard],
        data: { roles: ['ROLE_ADMIN'] }
      },
      {
        path: 'notifications',
        loadChildren: () => import('./notifications/notifications.module').then(m => m.NotificationsModule)
      }
    ]
  },
  {
    path: '**',
    redirectTo: '/dashboard'
  }
];
