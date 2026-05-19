import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { debounceTime, distinctUntilChanged, Subject, switchMap, of } from 'rxjs';
import { TransactionService } from '../../../core/services/transaction.service';
import { BookService } from '../../../core/services/book.service';
import { MemberService } from '../../../core/services/member.service';
import { ToastService } from '../../../core/services/toast.service';
import { Book } from '../../../core/models/book.model';
import { Member } from '../../../core/models/member.model';
import { Transaction } from '../../../core/models/transaction.model';

@Component({
  selector: 'app-issue-book',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule, RouterLink],
  template: `
    <div class="d-flex align-items-center gap-2 mb-4">
      <a routerLink="/transactions" class="btn btn-sm btn-outline-secondary">
        <i class="bi bi-arrow-left"></i>
      </a>
      <div>
        <h4 class="mb-0 fw-bold">Issue Book</h4>
        <small class="text-muted">Issue a book to a library member</small>
      </div>
    </div>

    <div class="row g-4">
      <!-- Form -->
      <div class="col-lg-6">
        <div class="card shadow-sm border-0">
          <div class="card-body p-4">
            <form [formGroup]="form" (ngSubmit)="submit()">

              <!-- Book search -->
              <div class="mb-3">
                <label class="form-label">Search Book <span class="text-danger">*</span></label>
                <input class="form-control" [class.is-invalid]="invalid('bookId')"
                       placeholder="Type title, author or ISBN..."
                       [(ngModel)]="bookQuery" [ngModelOptions]="{standalone: true}"
                       (ngModelChange)="bookSearch$.next($event)">
                @if (bookResults.length > 0) {
                  <ul class="list-group mt-1 shadow-sm" style="position:absolute;z-index:200;width:calc(100% - 3rem)">
                    @for (b of bookResults; track b.id) {
                      <li class="list-group-item list-group-item-action d-flex justify-content-between align-items-center"
                          (click)="selectBook(b)" style="cursor:pointer">
                        <div>
                          <div class="fw-medium">{{ b.title }}</div>
                          <small class="text-muted">{{ b.author }} · {{ b.isbn }}</small>
                        </div>
                        <span [class]="b.availableCopies > 0 ? 'badge bg-success' : 'badge bg-danger'">
                          {{ b.availableCopies }} avail.
                        </span>
                      </li>
                    }
                  </ul>
                }
                <div class="invalid-feedback">Please select a book</div>
              </div>

              <!-- Selected book preview -->
              @if (selectedBook) {
                <div class="alert alert-primary py-2 small d-flex align-items-center gap-2 mb-3">
                  <i class="bi bi-book-fill"></i>
                  <div>
                    <strong>{{ selectedBook.title }}</strong> by {{ selectedBook.author }}
                    <span class="ms-2 badge bg-primary">{{ selectedBook.availableCopies }} available</span>
                  </div>
                  <button type="button" class="btn-close ms-auto btn-close-sm" (click)="clearBook()"></button>
                </div>
              }

              <!-- Member search -->
              <div class="mb-3">
                <label class="form-label">Search Member <span class="text-danger">*</span></label>
                <input class="form-control" [class.is-invalid]="invalid('memberId')"
                       placeholder="Type name or email..."
                       [(ngModel)]="memberQuery" [ngModelOptions]="{standalone: true}"
                       (ngModelChange)="memberSearch$.next($event)">
                @if (memberResults.length > 0) {
                  <ul class="list-group mt-1 shadow-sm" style="position:absolute;z-index:200;width:calc(100% - 3rem)">
                    @for (m of memberResults; track m.id) {
                      <li class="list-group-item list-group-item-action d-flex justify-content-between align-items-center"
                          (click)="selectMember(m)" style="cursor:pointer">
                        <div>
                          <div class="fw-medium">{{ m.name }}</div>
                          <small class="text-muted">{{ m.email }}</small>
                        </div>
                        <span [class]="m.status === 'ACTIVE' ? 'badge bg-success' : 'badge bg-secondary'">
                          {{ m.status }}
                        </span>
                      </li>
                    }
                  </ul>
                }
                <div class="invalid-feedback">Please select a member</div>
              </div>

              <!-- Selected member preview -->
              @if (selectedMember) {
                <div class="alert alert-success py-2 small d-flex align-items-center gap-2 mb-3">
                  <i class="bi bi-person-fill"></i>
                  <div>
                    <strong>{{ selectedMember.name }}</strong>
                    <span class="ms-2 text-muted">{{ selectedMember.email }}</span>
                  </div>
                  <button type="button" class="btn-close ms-auto btn-close-sm" (click)="clearMember()"></button>
                </div>
              }

              <button type="submit" class="btn btn-primary w-100 mt-2"
                      [disabled]="form.invalid || submitting">
                @if (submitting) {
                  <span class="spinner-border spinner-border-sm me-1"></span>
                }
                <i class="bi bi-box-arrow-in-right me-1"></i> Issue Book
              </button>
            </form>
          </div>
        </div>
      </div>

      <!-- Result -->
      <div class="col-lg-6">
        @if (issuedTransaction) {
          <div class="card border-0 shadow-sm border-start border-4 border-success">
            <div class="card-body p-4">
              <div class="d-flex align-items-center gap-2 mb-3">
                <i class="bi bi-check-circle-fill text-success fs-4"></i>
                <h6 class="mb-0 fw-bold">Book Issued Successfully</h6>
              </div>
              <table class="table table-sm table-borderless mb-0">
                <tr><td class="text-muted w-40">Transaction ID</td><td class="fw-medium">#{{ issuedTransaction.id }}</td></tr>
                <tr><td class="text-muted">Book</td><td>{{ issuedTransaction.bookTitle }}</td></tr>
                <tr><td class="text-muted">ISBN</td><td><code>{{ issuedTransaction.bookIsbn }}</code></td></tr>
                <tr><td class="text-muted">Member</td><td>{{ issuedTransaction.memberName }}</td></tr>
                <tr><td class="text-muted">Issued At</td><td>{{ issuedTransaction.issuedAt | date:'dd MMM yyyy, HH:mm' }}</td></tr>
                <tr><td class="text-muted">Due Date</td><td class="fw-semibold text-warning">{{ issuedTransaction.dueDate | date:'dd MMM yyyy' }}</td></tr>
              </table>
            </div>
          </div>
        }
      </div>
    </div>
  `
})
export class IssueBookComponent implements OnInit {
  private fb      = inject(FormBuilder);
  private txnSvc  = inject(TransactionService);
  private bookSvc = inject(BookService);
  private memSvc  = inject(MemberService);
  private toast   = inject(ToastService);

  form = this.fb.group({
    bookId:   [null as number | null, Validators.required],
    memberId: [null as number | null, Validators.required]
  });

  bookQuery    = '';
  memberQuery  = '';
  bookResults: Book[]     = [];
  memberResults: Member[] = [];
  selectedBook: Book | null     = null;
  selectedMember: Member | null = null;
  issuedTransaction: Transaction | null = null;
  submitting = false;

  bookSearch$   = new Subject<string>();
  memberSearch$ = new Subject<string>();

  ngOnInit(): void {
    this.bookSearch$.pipe(
      debounceTime(300), distinctUntilChanged(),
      switchMap(q => q.length >= 2
        ? this.bookSvc.search({ title: q }, { page: 0, size: 6, sortBy: 'title', direction: 'asc' })
        : of(null))
    ).subscribe(p => this.bookResults = p?.content ?? []);

    this.memberSearch$.pipe(
      debounceTime(300), distinctUntilChanged(),
      switchMap(q => q.length >= 2
        ? this.memSvc.search({ name: q }, { page: 0, size: 6, sortBy: 'name', direction: 'asc' })
        : of(null))
    ).subscribe(p => this.memberResults = p?.content ?? []);
  }

  selectBook(b: Book): void {
    this.selectedBook  = b;
    this.bookQuery     = b.title;
    this.bookResults   = [];
    this.form.patchValue({ bookId: b.id });
  }

  selectMember(m: Member): void {
    this.selectedMember = m;
    this.memberQuery    = m.name;
    this.memberResults  = [];
    this.form.patchValue({ memberId: m.id });
  }

  clearBook(): void {
    this.selectedBook = null;
    this.bookQuery    = '';
    this.form.patchValue({ bookId: null });
  }

  clearMember(): void {
    this.selectedMember = null;
    this.memberQuery    = '';
    this.form.patchValue({ memberId: null });
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.submitting = true;
    const { bookId, memberId } = this.form.getRawValue();

    this.txnSvc.issue({ bookId: bookId!, memberId: memberId! }).subscribe({
      next: txn => {
        this.issuedTransaction = txn;
        this.toast.success('Book issued successfully');
        this.form.reset();
        this.clearBook();
        this.clearMember();
        this.submitting = false;
      },
      error: () => { this.submitting = false; }
    });
  }

  invalid(field: string): boolean {
    const c = this.form.get(field);
    return !!(c?.invalid && c.touched);
  }
}
