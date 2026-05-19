import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-pagination',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="d-flex align-items-center justify-content-between flex-wrap gap-2">
      <small class="text-muted">
        Showing {{ rangeStart }}–{{ rangeEnd }} of {{ totalElements }} records
      </small>
      <nav>
        <ul class="pagination pagination-sm mb-0">
          <li class="page-item" [class.disabled]="currentPage === 0">
            <button class="page-link" (click)="go(0)">
              <i class="bi bi-chevron-double-left"></i>
            </button>
          </li>
          <li class="page-item" [class.disabled]="currentPage === 0">
            <button class="page-link" (click)="go(currentPage - 1)">
              <i class="bi bi-chevron-left"></i>
            </button>
          </li>
          @for (p of pages; track p) {
            <li class="page-item" [class.active]="p === currentPage">
              <button class="page-link" (click)="go(p)">{{ p + 1 }}</button>
            </li>
          }
          <li class="page-item" [class.disabled]="currentPage === totalPages - 1">
            <button class="page-link" (click)="go(currentPage + 1)">
              <i class="bi bi-chevron-right"></i>
            </button>
          </li>
          <li class="page-item" [class.disabled]="currentPage === totalPages - 1">
            <button class="page-link" (click)="go(totalPages - 1)">
              <i class="bi bi-chevron-double-right"></i>
            </button>
          </li>
        </ul>
      </nav>
    </div>
  `
})
export class PaginationComponent {
  @Input() currentPage = 0;
  @Input() totalPages  = 0;
  @Input() totalElements = 0;
  @Input() pageSize    = 10;
  @Output() pageChange = new EventEmitter<number>();

  get rangeStart(): number { return this.currentPage * this.pageSize + 1; }
  get rangeEnd(): number   { return Math.min((this.currentPage + 1) * this.pageSize, this.totalElements); }

  get pages(): number[] {
    const total = this.totalPages;
    const cur   = this.currentPage;
    const delta = 2;
    const range: number[] = [];
    for (let i = Math.max(0, cur - delta); i <= Math.min(total - 1, cur + delta); i++) {
      range.push(i);
    }
    return range;
  }

  go(page: number): void {
    if (page >= 0 && page < this.totalPages) this.pageChange.emit(page);
  }
}
