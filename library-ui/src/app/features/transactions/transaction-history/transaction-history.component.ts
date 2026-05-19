import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { TransactionService } from '../../../core/services/transaction.service';
import { ToastService } from '../../../core/services/toast.service';
import { Transaction, TransactionStatus } from '../../../core/models/transaction.model';
import { Page, PageParams } from '../../../core/models/api.model';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';

type FilterMode = 'all' | 'overdue' | 'member' | 'book';

@Component({
  selector: 'app-transaction-history',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, PaginationComponent],
  template: `
    <div class="d-flex align-items-center justify-content-between mb-4">
      <div>
        <h4 class="mb-0 fw-bold">Transaction History</h4>
        <small class="text-muted">All book issue and return records</small>
      </div>
      <div class="d-flex gap-2">
        <button class="btn btn-sm btn-outline-warning" (click)="markOverdue()" [disabled]="marking">
          @if (marking) { <span class="spinner-border spinner-border-sm me-1"></span> }
          <i class="bi bi-exclamation-triangle me-1"></i> Mark Overdue
        </button>
        <a routerLink="/transactions/issue" class="btn btn-sm btn-primary">
          <i class="bi bi-plus-lg me-1"></i> Issue Book
        </a>
      </div>
    </div>

    <!-- Filter bar -->
    <div class="card shadow-sm border-0 mb-3">
      <div class="card-body py-3">
        <div class="row g-2 align-items-end">
          <div class="col-md-3">
            <label class="form-label mb-1 small">View</label>
            <select class="form-select form-select-sm" [(ngModel)]="filterMode" (ngModelChange)="onFilterChange()">
              <option value="all">All Transactions</option>
              <option value="overdue">Overdue Only</option>
              <option value="member">By Member ID</option>
              <option value="book">By Book ID</option>
            </select>
          </div>
          @if (filterMode === 'member') {
            <div class="col-md-3">
              <label class="form-label mb-1 small">Member ID</label>
              <div class="input-group input-group-sm">
                <input type="number" class="form-control" [(ngModel)]="filterId" placeholder="e.g. 1">
                <button class="btn btn-outline-primary" (click)="load()">Go</button>
              </div>
            </div>
          }
          @if (filterMode === 'book') {
            <div class="col-md-3">
              <label class="form-label mb-1 small">Book ID</label>
              <div class="input-group input-group-sm">
                <input type="number" class="form-control" [(ngModel)]="filterId" placeholder="e.g. 1">
                <button class="btn btn-outline-primary" (click)="load()">Go</button>
              </div>
            </div>
          }
          <div class="col-md-2 ms-auto">
            <label class="form-label mb-1 small">Page size</label>
            <select class="form-select form-select-sm" [(ngModel)]="pageParams.size" (ngModelChange)="load()">
              <option [value]="5">5</option>
              <option [value]="10">10</option>
              <option [value]="25">25</option>
              <option [value]="50">50</option>
            </select>
          </div>
        </div>
      </div>
    </div>

    <!-- Table -->
    <div class="card shadow-sm border-0">
      <div class="card-body p-0">
        <div class="table-responsive">
          <table class="table table-hover mb-0">
            <thead class="table-light">
              <tr>
                <th>#</th>
                <th (click)="sort('bookTitle')" style="cursor:pointer">
                  Book <i class="bi" [ngClass]="sortIcon('bookTitle')"></i>
                </th>
                <th (click)="sort('memberName')" style="cursor:pointer">
                  Member <i class="bi" [ngClass]="sortIcon('memberName')"></i>
                </th>
                <th (click)="sort('issuedAt')" style="cursor:pointer">
                  Issued <i class="bi" [ngClass]="sortIcon('issuedAt')"></i>
                </th>
                <th (click)="sort('dueDate')" style="cursor:pointer">
                  Due <i class="bi" [ngClass]="sortIcon('dueDate')"></i>
                </th>
                <th>Returned</th>
                <th>Status</th>
                <th class="text-end">Action</th>
              </tr>
            </thead>
            <tbody>
              @if (page?.content?.length === 0) {
                <tr><td colspan="8" class="text-center text-muted py-5">No transactions found</td></tr>
              }
              @for (t of page?.content; track t.id) {
                <tr [class.table-danger]="t.status === 'OVERDUE'">
                  <td class="text-muted small">{{ t.id }}</td>
                  <td>
                    <div class="fw-medium">{{ t.bookTitle }}</div>
                    <small class="text-muted"><code>{{ t.bookIsbn }}</code></small>
                  </td>
                  <td>
                    <div>{{ t.memberName }}</div>
                    <small class="text-muted">{{ t.memberEmail }}</small>
                  </td>
                  <td><small>{{ t.issuedAt | date:'dd MMM yyyy' }}</small></td>
                  <td>
                    <small [class.text-danger]="isOverdue(t)" [class.fw-semibold]="isOverdue(t)">
                      {{ t.dueDate | date:'dd MMM yyyy' }}
                    </small>
                  </td>
                  <td>
                    <small class="text-muted">{{ t.returnedAt ? (t.returnedAt | date:'dd MMM yyyy') : '—' }}</small>
                  </td>
                  <td>
                    <span class="badge rounded-pill" [ngClass]="statusBadge(t.status)">{{ t.status }}</span>
                  </td>
                  <td class="text-end">
                    @if (t.status !== 'RETURNED') {
                      <a routerLink="/transactions/return" class="btn btn-sm btn-outline-success">
                        <i class="bi bi-box-arrow-left"></i>
                      </a>
                    }
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
      @if (page && page.totalPages > 1) {
        <div class="card-footer bg-white border-top py-3">
          <app-pagination
            [currentPage]="pageParams.page"
            [totalPages]="page.totalPages"
            [totalElements]="page.totalElements"
            [pageSize]="pageParams.size"
            (pageChange)="onPageChange($event)" />
        </div>
      }
    </div>
  `
})
export class TransactionHistoryComponent implements OnInit {
  private txnSvc = inject(TransactionService);
  private toast  = inject(ToastService);

  page: Page<Transaction> | null = null;
  filterMode: FilterMode = 'all';
  filterId: number | null = null;
  marking = false;

  pageParams: PageParams = { page: 0, size: 10, sortBy: 'issuedAt', direction: 'desc' };

  ngOnInit(): void { this.load(); }

  load(): void {
    let obs;
    switch (this.filterMode) {
      case 'overdue':
        obs = this.txnSvc.getOverdue({ ...this.pageParams, sortBy: 'dueDate', direction: 'asc' });
        break;
      case 'member':
        obs = this.filterId
          ? this.txnSvc.getByMember(this.filterId, this.pageParams)
          : this.txnSvc.getAll(this.pageParams);
        break;
      case 'book':
        obs = this.filterId
          ? this.txnSvc.getByBook(this.filterId, this.pageParams)
          : this.txnSvc.getAll(this.pageParams);
        break;
      default:
        obs = this.txnSvc.getAll(this.pageParams);
    }
    obs.subscribe(p => this.page = p);
  }

  onFilterChange(): void {
    this.filterId = null;
    this.pageParams.page = 0;
    this.load();
  }

  sort(field: string): void {
    if (this.pageParams.sortBy === field) {
      this.pageParams.direction = this.pageParams.direction === 'asc' ? 'desc' : 'asc';
    } else {
      this.pageParams.sortBy = field;
      this.pageParams.direction = 'desc';
    }
    this.load();
  }

  sortIcon(field: string): string {
    if (this.pageParams.sortBy !== field) return 'bi-arrow-down-up text-muted';
    return this.pageParams.direction === 'asc' ? 'bi-sort-up' : 'bi-sort-down';
  }

  onPageChange(page: number): void {
    this.pageParams.page = page;
    this.load();
  }

  markOverdue(): void {
    this.marking = true;
    this.txnSvc.markOverdue().subscribe({
      next: count => {
        this.toast.success(`${count} transaction(s) marked as OVERDUE`);
        this.marking = false;
        this.load();
      },
      error: () => { this.marking = false; }
    });
  }

  isOverdue(t: Transaction): boolean {
    return t.status !== 'RETURNED' && new Date(t.dueDate) < new Date();
  }

  statusBadge(status: TransactionStatus): string {
    const map: Record<TransactionStatus, string> = {
      ISSUED: 'badge-issued', RETURNED: 'badge-returned', OVERDUE: 'badge-overdue'
    };
    return map[status] ?? 'bg-secondary';
  }
}
