import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { TransactionService } from '../../../core/services/transaction.service';
import { ToastService } from '../../../core/services/toast.service';
import { Transaction } from '../../../core/models/transaction.model';

@Component({
  selector: 'app-return-book',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="d-flex align-items-center gap-2 mb-4">
      <a routerLink="/transactions" class="btn btn-sm btn-outline-secondary">
        <i class="bi bi-arrow-left"></i>
      </a>
      <div>
        <h4 class="mb-0 fw-bold">Return Book</h4>
        <small class="text-muted">Process a book return by transaction ID</small>
      </div>
    </div>

    <div class="row g-4">
      <!-- Lookup form -->
      <div class="col-lg-5">
        <div class="card shadow-sm border-0">
          <div class="card-body p-4">
            <form [formGroup]="lookupForm" (ngSubmit)="lookup()">
              <label class="form-label">Transaction ID <span class="text-danger">*</span></label>
              <div class="input-group">
                <span class="input-group-text"><i class="bi bi-hash"></i></span>
                <input type="number" class="form-control" formControlName="transactionId"
                       placeholder="e.g. 42" [class.is-invalid]="invalidLookup()">
                <button class="btn btn-outline-primary" type="submit" [disabled]="lookupForm.invalid || looking">
                  @if (looking) { <span class="spinner-border spinner-border-sm"></span> }
                  @else { <i class="bi bi-search"></i> }
                </button>
                <div class="invalid-feedback">Enter a valid transaction ID</div>
              </div>
            </form>

            <!-- Transaction preview -->
            @if (transaction) {
              <div class="mt-4">
                <h6 class="fw-semibold mb-3">Transaction Details</h6>
                <table class="table table-sm table-borderless mb-0">
                  <tr><td class="text-muted">ID</td><td class="fw-medium">#{{ transaction.id }}</td></tr>
                  <tr><td class="text-muted">Book</td><td>{{ transaction.bookTitle }}</td></tr>
                  <tr><td class="text-muted">Member</td><td>{{ transaction.memberName }}</td></tr>
                  <tr><td class="text-muted">Issued</td><td>{{ transaction.issuedAt | date:'dd MMM yyyy' }}</td></tr>
                  <tr>
                    <td class="text-muted">Due</td>
                    <td [class.text-danger]="isOverdue(transaction)">
                      {{ transaction.dueDate | date:'dd MMM yyyy' }}
                      @if (isOverdue(transaction)) {
                        <span class="badge badge-overdue ms-1">OVERDUE</span>
                      }
                    </td>
                  </tr>
                  <tr>
                    <td class="text-muted">Status</td>
                    <td><span class="badge rounded-pill" [ngClass]="statusBadge(transaction.status)">{{ transaction.status }}</span></td>
                  </tr>
                </table>

                @if (transaction.status !== 'RETURNED') {
                  <button class="btn btn-success w-100 mt-3" (click)="returnBook()" [disabled]="returning">
                    @if (returning) { <span class="spinner-border spinner-border-sm me-1"></span> }
                    <i class="bi bi-box-arrow-left me-1"></i> Confirm Return
                  </button>
                } @else {
                  <div class="alert alert-secondary mt-3 py-2 small text-center">
                    <i class="bi bi-info-circle me-1"></i> This book has already been returned.
                  </div>
                }
              </div>
            }
          </div>
        </div>
      </div>

      <!-- Return confirmation -->
      <div class="col-lg-7">
        @if (returnedTransaction) {
          <div class="card border-0 shadow-sm border-start border-4 border-success">
            <div class="card-body p-4">
              <div class="d-flex align-items-center gap-2 mb-3">
                <i class="bi bi-check-circle-fill text-success fs-4"></i>
                <h6 class="mb-0 fw-bold">Book Returned Successfully</h6>
              </div>
              <table class="table table-sm table-borderless mb-0">
                <tr><td class="text-muted w-40">Transaction ID</td><td class="fw-medium">#{{ returnedTransaction.id }}</td></tr>
                <tr><td class="text-muted">Book</td><td>{{ returnedTransaction.bookTitle }}</td></tr>
                <tr><td class="text-muted">Member</td><td>{{ returnedTransaction.memberName }}</td></tr>
                <tr><td class="text-muted">Issued At</td><td>{{ returnedTransaction.issuedAt | date:'dd MMM yyyy' }}</td></tr>
                <tr><td class="text-muted">Returned At</td><td class="text-success fw-semibold">{{ returnedTransaction.returnedAt | date:'dd MMM yyyy, HH:mm' }}</td></tr>
              </table>
            </div>
          </div>
        }
      </div>
    </div>
  `
})
export class ReturnBookComponent {
  private fb     = inject(FormBuilder);
  private txnSvc = inject(TransactionService);
  private toast  = inject(ToastService);

  lookupForm = this.fb.group({
    transactionId: [null as number | null, [Validators.required, Validators.min(1)]]
  });

  transaction: Transaction | null         = null;
  returnedTransaction: Transaction | null = null;
  looking  = false;
  returning = false;

  lookup(): void {
    if (this.lookupForm.invalid) return;
    this.looking = true;
    this.transaction = null;
    const id = this.lookupForm.value.transactionId!;

    this.txnSvc.getById(id).subscribe({
      next: txn => { this.transaction = txn; this.looking = false; },
      error: ()  => { this.looking = false; }
    });
  }

  returnBook(): void {
    if (!this.transaction) return;
    this.returning = true;

    this.txnSvc.return(this.transaction.id).subscribe({
      next: txn => {
        this.returnedTransaction = txn;
        this.transaction = null;
        this.lookupForm.reset();
        this.toast.success('Book returned successfully');
        this.returning = false;
      },
      error: () => { this.returning = false; }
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

  invalidLookup(): boolean {
    const c = this.lookupForm.get('transactionId');
    return !!(c?.invalid && c.touched);
  }
}
