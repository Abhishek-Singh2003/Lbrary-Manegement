import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { debounceTime, distinctUntilChanged, Subject, switchMap } from 'rxjs';
import { BookService } from '../../../core/services/book.service';
import { ToastService } from '../../../core/services/toast.service';
import { Book, BookCategory, BOOK_CATEGORIES } from '../../../core/models/book.model';
import { Page, PageParams } from '../../../core/models/api.model';
import { PaginationComponent } from '../../../shared/components/pagination/pagination.component';
import { ConfirmModalComponent } from '../../../shared/components/confirm-modal/confirm-modal.component';

@Component({
  selector: 'app-book-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule, PaginationComponent, ConfirmModalComponent],
  template: `
    @if (showConfirm) {
      <app-confirm-modal
        title="Delete Book"
        [message]="'Delete &quot;' + selectedBook?.title + '&quot;? This cannot be undone.'"
        confirmLabel="Delete"
        (confirm)="confirmDelete()"
        (cancel)="showConfirm = false" />
    }

    <div class="d-flex align-items-center justify-content-between mb-4">
      <div>
        <h4 class="mb-0 fw-bold">Books</h4>
        <small class="text-muted">Manage your book catalogue</small>
      </div>
      <a routerLink="/books/new" class="btn btn-primary btn-sm">
        <i class="bi bi-plus-lg me-1"></i> Add Book
      </a>
    </div>

    <!-- Search bar -->
    <div class="card shadow-sm border-0 mb-3">
      <div class="card-body py-3">
        <div class="row g-2">
          <div class="col-md-3">
            <input class="form-control form-control-sm" placeholder="Search title..."
                   [(ngModel)]="search.title" (ngModelChange)="onSearchChange()">
          </div>
          <div class="col-md-3">
            <input class="form-control form-control-sm" placeholder="Search author..."
                   [(ngModel)]="search.author" (ngModelChange)="onSearchChange()">
          </div>
          <div class="col-md-2">
            <input class="form-control form-control-sm" placeholder="ISBN..."
                   [(ngModel)]="search.isbn" (ngModelChange)="onSearchChange()">
          </div>
          <div class="col-md-2">
            <select class="form-select form-select-sm" [(ngModel)]="search.category" (ngModelChange)="onSearchChange()">
              <option [ngValue]="null">All Categories</option>
              @for (cat of categories; track cat) {
                <option [value]="cat">{{ cat }}</option>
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
                <th (click)="sort('title')" style="cursor:pointer">
                  Title <i class="bi" [ngClass]="sortIcon('title')"></i>
                </th>
                <th (click)="sort('author')" style="cursor:pointer">
                  Author <i class="bi" [ngClass]="sortIcon('author')"></i>
                </th>
                <th>ISBN</th>
                <th>Category</th>
                <th class="text-center">Total</th>
                <th class="text-center">Available</th>
                <th>Shelf</th>
                <th class="text-end">Actions</th>
              </tr>
            </thead>
            <tbody>
              @if (page?.content?.length === 0) {
                <tr><td colspan="8" class="text-center text-muted py-5">No books found</td></tr>
              }
              @for (book of page?.content; track book.id) {
                <tr>
                  <td>
                    <div class="fw-medium">{{ book.title }}</div>
                  </td>
                  <td>{{ book.author }}</td>
                  <td><code class="small">{{ book.isbn }}</code></td>
                  <td>
                    @if (book.category) {
                      <span class="badge bg-secondary bg-opacity-10 text-secondary">{{ book.category }}</span>
                    }
                  </td>
                  <td class="text-center">{{ book.totalCopies }}</td>
                  <td class="text-center">
                    <span [class]="book.availableCopies === 0 ? 'text-danger fw-semibold' : 'text-success fw-semibold'">
                      {{ book.availableCopies }}
                    </span>
                  </td>
                  <td><small class="text-muted">{{ book.shelfLocation ?? '—' }}</small></td>
                  <td class="text-end">
                    <a [routerLink]="['/books', book.id, 'edit']" class="btn btn-sm btn-outline-primary me-1">
                      <i class="bi bi-pencil"></i>
                    </a>
                    <button class="btn btn-sm btn-outline-danger" (click)="askDelete(book)">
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
export class BookListComponent implements OnInit {
  private bookSvc  = inject(BookService);
  private toast    = inject(ToastService);

  page: Page<Book> | null = null;
  categories = BOOK_CATEGORIES;
  showConfirm  = false;
  selectedBook: Book | null = null;

  search = { title: '', author: '', isbn: '', category: null as BookCategory | null };
  pageParams: PageParams = { page: 0, size: 10, sortBy: 'title', direction: 'asc' };

  private searchSubject = new Subject<void>();

  ngOnInit(): void {
    this.searchSubject.pipe(
      debounceTime(350),
      distinctUntilChanged(),
      switchMap(() => this.isSearchActive()
        ? this.bookSvc.search(this.search, { ...this.pageParams, page: 0 })
        : this.bookSvc.getAll(this.pageParams))
    ).subscribe(p => this.page = p);

    this.load();
  }

  load(): void {
    const obs = this.isSearchActive()
      ? this.bookSvc.search(this.search, this.pageParams)
      : this.bookSvc.getAll(this.pageParams);
    obs.subscribe(p => this.page = p);
  }

  onSearchChange(): void { this.searchSubject.next(); }

  clearSearch(): void {
    this.search = { title: '', author: '', isbn: '', category: null };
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

  askDelete(book: Book): void {
    this.selectedBook = book;
    this.showConfirm  = true;
  }

  confirmDelete(): void {
    if (!this.selectedBook) return;
    this.bookSvc.delete(this.selectedBook.id).subscribe({
      next: () => {
        this.toast.success(`"${this.selectedBook!.title}" deleted`);
        this.showConfirm = false;
        this.load();
      }
    });
  }

  private isSearchActive(): boolean {
    return !!(this.search.title || this.search.author || this.search.isbn || this.search.category);
  }
}
