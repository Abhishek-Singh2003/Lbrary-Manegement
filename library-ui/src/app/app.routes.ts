import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  {
    path: 'dashboard',
    loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },
  {
    path: 'books',
    loadComponent: () => import('./features/books/book-list/book-list.component').then(m => m.BookListComponent)
  },
  {
    path: 'books/new',
    loadComponent: () => import('./features/books/book-form/book-form.component').then(m => m.BookFormComponent)
  },
  {
    path: 'books/:id/edit',
    loadComponent: () => import('./features/books/book-form/book-form.component').then(m => m.BookFormComponent)
  },
  {
    path: 'members',
    loadComponent: () => import('./features/members/member-list/member-list.component').then(m => m.MemberListComponent)
  },
  {
    path: 'members/new',
    loadComponent: () => import('./features/members/member-form/member-form.component').then(m => m.MemberFormComponent)
  },
  {
    path: 'members/:id/edit',
    loadComponent: () => import('./features/members/member-form/member-form.component').then(m => m.MemberFormComponent)
  },
  {
    path: 'transactions',
    loadComponent: () => import('./features/transactions/transaction-history/transaction-history.component').then(m => m.TransactionHistoryComponent)
  },
  {
    path: 'transactions/issue',
    loadComponent: () => import('./features/transactions/issue-book/issue-book.component').then(m => m.IssueBookComponent)
  },
  {
    path: 'transactions/return',
    loadComponent: () => import('./features/transactions/return-book/return-book.component').then(m => m.ReturnBookComponent)
  },
  { path: '**', redirectTo: 'dashboard' }
];
