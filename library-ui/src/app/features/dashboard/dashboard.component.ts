import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { BookService } from '../../core/services/book.service';
import { MemberService } from '../../core/services/member.service';
import { TransactionService } from '../../core/services/transaction.service';
import { Transaction } from '../../core/models/transaction.model';

interface StatCard {
  label: string; value: number; icon: string;
  bg: string; iconBg: string; route: string;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="d-flex align-items-center justify-content-between mb-4">
      <div>
        <h4 class="mb-0 fw-bold">Dashboard</h4>
        <small class="text-muted">Library overview at a glance</small>
      </div>
    </div>

    <!-- Stat cards -->
    <div class="row g-3 mb-4">
      @for (card of stats; track card.label) {
        <div class="col-sm-6 col-xl-3">
          <div class="card stat-card shadow-sm h-100" [routerLink]="card.route" style="cursor:pointer">
            <div class="card-body d-flex align-items-center gap-3 p-4">
              <div class="stat-icon" [ngClass]="card.iconBg">
                <i [class]="card.icon + ' fs-4'" [ngClass]="card.bg.replace('bg-','text-')"></i>
              </div>
              <div>
                <div class="fs-2 fw-bold lh-1">{{ card.value }}</div>
                <div class="text-muted small mt-1">{{ card.label }}</div>
              </div>
            </div>
          </div>
        </div>
      }
    </div>

    <!-- Recent transactions -->
    <div class="card shadow-sm border-0">
      <div class="card-header bg-white d-flex align-items-center justify-content-between py-3">
        <span class="fw-semibold">Recent Transactions</span>
        <a routerLink="/transactions" class="btn btn-sm btn-outline-primary">View All</a>
      </div>
      <div class="card-body p-0">
        <div class="table-responsive">
          <table class="table table-hover mb-0">
            <thead class="table-light">
              <tr>
                <th>#</th><th>Book</th><th>Member</th>
                <th>Issued</th><th>Due</th><th>Status</th>
              </tr>
            </thead>
            <tbody>
              @if (recentTransactions.length === 0) {
                <tr><td colspan="6" class="text-center text-muted py-4">No transactions yet</td></tr>
              }
              @for (t of recentTransactions; track t.id) {
                <tr>
                  <td class="text-muted">{{ t.id }}</td>
                  <td>
                    <div class="fw-medium">{{ t.bookTitle }}</div>
                    <small class="text-muted">{{ t.bookIsbn }}</small>
                  </td>
                  <td>
                    <div>{{ t.memberName }}</div>
                    <small class="text-muted">{{ t.memberEmail }}</small>
                  </td>
                  <td>{{ t.issuedAt | date:'dd MMM yyyy' }}</td>
                  <td [class.text-danger]="isOverdue(t)">{{ t.dueDate | date:'dd MMM yyyy' }}</td>
                  <td><span class="badge rounded-pill" [ngClass]="statusBadge(t.status)">{{ t.status }}</span></td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    </div>
  `
})
export class DashboardComponent implements OnInit {
  private bookSvc   = inject(BookService);
  private memberSvc = inject(MemberService);
  private txnSvc    = inject(TransactionService);

  stats: StatCard[] = [];
  recentTransactions: Transaction[] = [];

  ngOnInit(): void {
    const defaultPage = { page: 0, size: 1, sortBy: 'id', direction: 'asc' as const };

    forkJoin({
      books:    this.bookSvc.getAll(defaultPage),
      members:  this.memberSvc.getAll(defaultPage),
      txns:     this.txnSvc.getAll({ page: 0, size: 5, sortBy: 'issuedAt', direction: 'desc' }),
      overdue:  this.txnSvc.getOverdue({ page: 0, size: 1, sortBy: 'dueDate', direction: 'asc' })
    }).subscribe(({ books, members, txns, overdue }) => {
      this.stats = [
        { label: 'Total Books',    value: books.totalElements,   icon: 'bi bi-journals',    bg: 'bg-primary',   iconBg: 'bg-primary bg-opacity-10',   route: '/books' },
        { label: 'Total Members',  value: members.totalElements, icon: 'bi bi-people',      bg: 'bg-success',   iconBg: 'bg-success bg-opacity-10',   route: '/members' },
        { label: 'Active Issues',  value: txns.totalElements,    icon: 'bi bi-arrow-right-circle', bg: 'bg-warning', iconBg: 'bg-warning bg-opacity-10', route: '/transactions' },
        { label: 'Overdue',        value: overdue.totalElements, icon: 'bi bi-exclamation-triangle', bg: 'bg-danger', iconBg: 'bg-danger bg-opacity-10', route: '/transactions' }
      ];
      this.recentTransactions = txns.content;
    });
  }

  isOverdue(t: Transaction): boolean {
    return t.status !== 'RETURNED' && new Date(t.dueDate) < new Date();
  }

  statusBadge(status: string): string {
    const map: Record<string, string> = {
      ISSUED: 'badge-issued', RETURNED: 'badge-returned', OVERDUE: 'badge-overdue'
    };
    return map[status] ?? 'bg-secondary';
  }
}
