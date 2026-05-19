import { Component } from '@angular/core';
import { RouterModule, RouterLink, RouterLinkActive } from '@angular/router';
import { ToastComponent } from './shared/components/toast/toast.component';
import { SpinnerComponent } from './shared/components/spinner/spinner.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterModule, RouterLink, RouterLinkActive, ToastComponent, SpinnerComponent],
  template: `
    <app-spinner />
    <app-toast />

    <!-- Sidebar -->
    <nav class="sidebar d-flex flex-column">
      <a class="brand" routerLink="/dashboard">
        <i class="bi bi-book-half me-2"></i> LibraryMS
      </a>
      <ul class="nav flex-column mt-2 flex-grow-1">
        <li class="nav-item">
          <a class="nav-link" routerLink="/dashboard" routerLinkActive="active">
            <i class="bi bi-speedometer2"></i> Dashboard
          </a>
        </li>

        <li class="px-3 mt-3 mb-1">
          <small class="text-uppercase fw-semibold" style="color:#6c757d;font-size:.7rem;letter-spacing:.08em">
            Catalogue
          </small>
        </li>
        <li class="nav-item">
          <a class="nav-link" routerLink="/books" routerLinkActive="active">
            <i class="bi bi-journals"></i> Books
          </a>
        </li>
        <li class="nav-item">
          <a class="nav-link" routerLink="/members" routerLinkActive="active">
            <i class="bi bi-people"></i> Members
          </a>
        </li>

        <li class="px-3 mt-3 mb-1">
          <small class="text-uppercase fw-semibold" style="color:#6c757d;font-size:.7rem;letter-spacing:.08em">
            Transactions
          </small>
        </li>
        <li class="nav-item">
          <a class="nav-link" routerLink="/transactions/issue" routerLinkActive="active">
            <i class="bi bi-box-arrow-in-right"></i> Issue Book
          </a>
        </li>
        <li class="nav-item">
          <a class="nav-link" routerLink="/transactions/return" routerLinkActive="active">
            <i class="bi bi-box-arrow-left"></i> Return Book
          </a>
        </li>
        <li class="nav-item">
          <a class="nav-link" routerLink="/transactions" routerLinkActive="active"
             [routerLinkActiveOptions]="{ exact: true }">
            <i class="bi bi-clock-history"></i> History
          </a>
        </li>
      </ul>
    </nav>

    <!-- Main -->
    <div class="main-wrapper">
      <header class="topbar">
        <span class="fw-semibold text-secondary">Library Management System</span>
        <span class="ms-auto badge bg-primary-subtle text-primary">v1.0</span>
      </header>
      <main class="page-content">
        <router-outlet />
      </main>
    </div>
  `
})
export class AppComponent {}
