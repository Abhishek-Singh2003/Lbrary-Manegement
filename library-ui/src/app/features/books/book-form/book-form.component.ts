import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { BookService } from '../../../core/services/book.service';
import { ToastService } from '../../../core/services/toast.service';
import { BOOK_CATEGORIES } from '../../../core/models/book.model';

function availableNotExceedTotal(control: AbstractControl): ValidationErrors | null {
  const total     = control.get('totalCopies')?.value;
  const available = control.get('availableCopies')?.value;
  if (total != null && available != null && available > total) {
    return { availableExceedsTotal: true };
  }
  return null;
}

@Component({
  selector: 'app-book-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="d-flex align-items-center gap-2 mb-4">
      <a routerLink="/books" class="btn btn-sm btn-outline-secondary">
        <i class="bi bi-arrow-left"></i>
      </a>
      <div>
        <h4 class="mb-0 fw-bold">{{ isEdit ? 'Edit Book' : 'Add Book' }}</h4>
        <small class="text-muted">{{ isEdit ? 'Update book details' : 'Add a new book to the catalogue' }}</small>
      </div>
    </div>

    <div class="row justify-content-center">
      <div class="col-lg-7">
        <div class="card shadow-sm border-0">
          <div class="card-body p-4">
            <form [formGroup]="form" (ngSubmit)="submit()">

              <!-- Cross-field error -->
              @if (form.errors?.['availableExceedsTotal'] && form.get('availableCopies')?.touched) {
                <div class="alert alert-danger py-2 small">
                  <i class="bi bi-exclamation-triangle me-1"></i>
                  Available copies cannot exceed total copies.
                </div>
              }

              <div class="row g-3">
                <div class="col-12">
                  <label class="form-label">Title <span class="text-danger">*</span></label>
                  <input class="form-control" formControlName="title" placeholder="e.g. Clean Code"
                         [class.is-invalid]="invalid('title')">
                  <div class="invalid-feedback">{{ error('title') }}</div>
                </div>

                <div class="col-md-6">
                  <label class="form-label">Author <span class="text-danger">*</span></label>
                  <input class="form-control" formControlName="author" placeholder="e.g. Robert C. Martin"
                         [class.is-invalid]="invalid('author')">
                  <div class="invalid-feedback">{{ error('author') }}</div>
                </div>

                <div class="col-md-6">
                  <label class="form-label">ISBN <span class="text-danger">*</span></label>
                  <input class="form-control" formControlName="isbn" placeholder="e.g. 978-0132350884"
                         [class.is-invalid]="invalid('isbn')">
                  <div class="invalid-feedback">{{ error('isbn') }}</div>
                </div>

                <div class="col-md-6">
                  <label class="form-label">Category</label>
                  <select class="form-select" formControlName="category">
                    <option [ngValue]="null">— Select category —</option>
                    @for (cat of categories; track cat) {
                      <option [value]="cat">{{ cat }}</option>
                    }
                  </select>
                </div>

                <div class="col-md-6">
                  <label class="form-label">Shelf Location</label>
                  <input class="form-control" formControlName="shelfLocation" placeholder="e.g. A1-01"
                         [class.is-invalid]="invalid('shelfLocation')">
                  <div class="invalid-feedback">{{ error('shelfLocation') }}</div>
                </div>

                <div class="col-md-6">
                  <label class="form-label">Total Copies <span class="text-danger">*</span></label>
                  <input type="number" class="form-control" formControlName="totalCopies" min="0"
                         [class.is-invalid]="invalid('totalCopies')">
                  <div class="invalid-feedback">{{ error('totalCopies') }}</div>
                </div>

                <div class="col-md-6">
                  <label class="form-label">Available Copies <span class="text-danger">*</span></label>
                  <input type="number" class="form-control" formControlName="availableCopies" min="0"
                         [class.is-invalid]="invalid('availableCopies')">
                  <div class="invalid-feedback">{{ error('availableCopies') }}</div>
                </div>
              </div>

              <div class="d-flex gap-2 mt-4">
                <button type="submit" class="btn btn-primary" [disabled]="form.invalid || submitting">
                  @if (submitting) {
                    <span class="spinner-border spinner-border-sm me-1"></span>
                  }
                  {{ isEdit ? 'Update Book' : 'Add Book' }}
                </button>
                <a routerLink="/books" class="btn btn-outline-secondary">Cancel</a>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  `
})
export class BookFormComponent implements OnInit {
  private fb       = inject(FormBuilder);
  private bookSvc  = inject(BookService);
  private toast    = inject(ToastService);
  private router   = inject(Router);
  private route    = inject(ActivatedRoute);

  categories = BOOK_CATEGORIES;
  isEdit     = false;
  submitting = false;
  bookId: number | null = null;

  form = this.fb.group({
    title:           ['', [Validators.required, Validators.maxLength(255)]],
    author:          ['', [Validators.required, Validators.maxLength(255)]],
    isbn:            ['', [Validators.required, Validators.pattern(/^[0-9\-]{10,20}$/)]],
    category:        [null as string | null],
    totalCopies:     [0, [Validators.required, Validators.min(0)]],
    availableCopies: [0, [Validators.required, Validators.min(0)]],
    shelfLocation:   ['', Validators.maxLength(50)]
  }, { validators: availableNotExceedTotal });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEdit = true;
      this.bookId = +id;
      this.bookSvc.getById(this.bookId).subscribe(book => {
        this.form.patchValue({
          title: book.title, author: book.author, isbn: book.isbn,
          category: book.category, totalCopies: book.totalCopies,
          availableCopies: book.availableCopies, shelfLocation: book.shelfLocation ?? ''
        });
      });
    }
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.submitting = true;
    const payload = this.form.getRawValue() as any;

    const obs = this.isEdit
      ? this.bookSvc.update(this.bookId!, payload)
      : this.bookSvc.create(payload);

    obs.subscribe({
      next: () => {
        this.toast.success(`Book ${this.isEdit ? 'updated' : 'added'} successfully`);
        this.router.navigate(['/books']);
      },
      error: () => { this.submitting = false; }
    });
  }

  invalid(field: string): boolean {
    const c = this.form.get(field);
    return !!(c?.invalid && c.touched);
  }

  error(field: string): string {
    const c = this.form.get(field);
    if (!c?.errors) return '';
    if (c.errors['required'])   return 'This field is required';
    if (c.errors['maxlength'])  return `Max ${c.errors['maxlength'].requiredLength} characters`;
    if (c.errors['min'])        return `Minimum value is ${c.errors['min'].min}`;
    if (c.errors['pattern'])    return 'ISBN must be 10–20 digits/hyphens';
    return 'Invalid value';
  }
}
