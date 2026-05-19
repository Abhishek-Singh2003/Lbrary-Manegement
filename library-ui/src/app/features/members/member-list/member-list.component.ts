import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged, Subject, switchMap } from 'rxjs';
import { MemberService } from '../../../core/services/member.service';
import { ToastService } from '../../../core/services/toast.service';
import { Member, MemberStatus, MEMBER_STATUSES } from '../../../core/models/member.model';
import { Page, PageParams } from '../../../core/models/api.model';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';

@Component({
  selector: 'app-member-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, PaginationComponent, ConfirmModalComponent],
  template: `
    @if (showConfirm) {
      <app-confirm-modal
        [title]="confirmConfig.title"
        [message]="confirmConfig.message"
        [confirmLabel]="confirmConfig.label"
        [confirmClass]="confirmConfig.cls"
        (confirm)="confirmAction()"
        (cancel)="showConfirm = false" />
    }

    <div class="d-flex align-items-center justify-content-between mb-4">
      <div>
        <h4 class="mb-0 fw-bold">Members</h4>
        <small class="text-muted">Manage library members</small>
      </div>
      <a routerLink="/members/new" class="btn btn-primary btn-sm">
        <i class="bi bi-plus-lg me-1"></i> Add Member
      </a>
    </div>

    <!-- Search -->
    <div class="card shadow-sm border-0 mb-3">
      <div class="card-body py-3">
        <div class="row g-2">
          <div class="col-md-4">
            <input class="form-control form-control-sm" placeholder="Search name..."
                   [(ngModel)]="search.name" (ngModelChange)="onSearchChange()">
          </div>
          <div class="col-md-4">
            <input class="form-control form-control-sm" placeholder="Search email..."
                   [(ngModel)]="search.email" (ngModelChange)="onSearchChange()">
          </div>
          <div class="col-md-2">
            <select class="form-select form-select-sm" [(ngModel)]="search.status" (ngModelChange)="onSearchChange()">
              <option [ngValue]="null">All Statuses</option>
              @for (s of statuses; track s) {
                <option [value]="s">{{ s }}</option>
              }
            </select>
          </div>
          <div class="col-md-2">
            <button class="btn btn-outline-secondary btn-sm w-100" (click)="clearSearch()">
              <i class="bi bi-x-circle me-1"></i> Clear
            </button>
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
                <th (click)="sort('name')" style="cursor:pointer">
                  Name <i class="bi" [ngClass]="sortIcon('name')"></i>
                </th>
                <th (click)="sort('email')" style="cursor:pointer">
                  Email <i class="bi" [ngClass]="sortIcon('email')"></i>
                </th>
                <th>Phone</th>
                <th>Status</th>
                <th (click)="sort('createdAt')" style="cursor:pointer">
                  Joined <i class="bi" [ngClass]="sortIcon('createdAt')"></i>
                </th>
                <th class="text-end">Actions</th>
              </tr>
            </thead>
            <tbody>
              @if (page?.content?.length === 0) {
                <tr><td colspan="6" class="text-center text-muted py-5">No members found</td></tr>
              }
              @for (m of page?.content; track m.id) {
                <tr>
                  <td class="fw-medium">{{ m.name }}</td>
                  <td>{{ m.email }}</td>
                  <td>{{ m.phone }}</td>
                  <td>
                    <span class="badge rounded-pill" [ngClass]="statusBadge(m.status)">{{ m.status }}</span>
                  </td>
                  <td><small class="text-muted">{{ m.createdAt | date:'dd MMM yyyy' }}</small></td>
                  <td class="text-end">
                    <a [routerLink]="['/members', m.id, 'edit']" class="btn btn-sm btn-outline-primary me-1">
                      <i class="bi bi-pencil"></i>
                    </a>
                    @if (m.status === 'ACTIVE') {
                      <button class="btn btn-sm btn-outline-warning me-1" (click)="askDeactivate(m)">
                        <i class="bi bi-person-dash"></i>
                      </button>
                    }
                    <button class="btn btn-sm btn-outline-danger" (click)="askDelete(m)">
                      <i class="bi bi-trash"></i>
                    </button>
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
export class MemberListComponent implements OnInit {
  private memberSvc = inject(MemberService);
  private toast     = inject(ToastService);

  page: Page<Member> | null = null;
  statuses = MEMBER_STATUSES;
  showConfirm = false;
  selectedMember: Member | null = null;
  pendingAction: 'delete' | 'deactivate' = 'delete';
  confirmConfig = { title: '', message: '', label: '', cls: '' };

  search = { name: '', email: '', status: null as MemberStatus | null };
  pageParams: PageParams = { page: 0, size: 10, sortBy: 'name', direction: 'asc' };

  private searchSubject = new Subject<void>();

  ngOnInit(): void {
    this.searchSubject.pipe(
      debounceTime(350),
      distinctUntilChanged(),
      switchMap(() => this.isSearchActive()
        ? this.memberSvc.search(this.search, { ...this.pageParams, page: 0 })
        : this.memberSvc.getAll(this.pageParams))
    ).subscribe(p => this.page = p);

    this.load();
  }

  load(): void {
    const obs = this.isSearchActive()
      ? this.memberSvc.search(this.search, this.pageParams)
      : this.memberSvc.getAll(this.pageParams);
    obs.subscribe(p => this.page = p);
  }

  onSearchChange(): void { this.searchSubject.next(); }

  clearSearch(): void {
    this.search = { name: '', email: '', status: null };
    this.pageParams.page = 0;
    this.load();
  }

  sort(field: string): void {
    if (this.pageParams.sortBy === field) {
      this.pageParams.direction = this.pageParams.direction === 'asc' ? 'desc' : 'asc';
    } else {
      this.pageParams.sortBy = field;
      this.pageParams.direction = 'asc';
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

  askDeactivate(m: Member): void {
    this.selectedMember = m;
    this.pendingAction  = 'deactivate';
    this.confirmConfig  = {
      title: 'Deactivate Member',
      message: `Deactivate "${m.name}"? They will not be able to borrow books.`,
      label: 'Deactivate', cls: 'btn-warning'
    };
    this.showConfirm = true;
  }

  askDelete(m: Member): void {
    this.selectedMember = m;
    this.pendingAction  = 'delete';
    this.confirmConfig  = {
      title: 'Delete Member',
      message: `Permanently delete "${m.name}"? This cannot be undone.`,
      label: 'Delete', cls: 'btn-danger'
    };
    this.showConfirm = true;
  }

  confirmAction(): void {
    if (!this.selectedMember) return;

    if (this.pendingAction === 'delete') {
      this.memberSvc.delete(this.selectedMember.id).subscribe({
        next: () => {
          this.toast.success(`"${this.selectedMember!.name}" deleted`);
          this.showConfirm = false;
          this.load();
        }
      });
    } else {
      this.memberSvc.deactivate(this.selectedMember.id).subscribe({
        next: () => {
          this.toast.success(`"${this.selectedMember!.name}" deactivated`);
          this.showConfirm = false;
          this.load();
        }
      });
    }
  }

  statusBadge(status: MemberStatus): string {
    const map: Record<MemberStatus, string> = {
      ACTIVE: 'badge-active', INACTIVE: 'badge-inactive',
      SUSPENDED: 'badge-suspended', EXPIRED: 'bg-secondary'
    };
    return map[status] ?? 'bg-secondary';
  }

  private isSearchActive(): boolean {
    return !!(this.search.name || this.search.email || this.search.status);
  }
}
