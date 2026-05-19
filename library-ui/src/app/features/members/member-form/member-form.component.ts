import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { MemberService } from '../../../core/services/member.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'app-member-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="d-flex align-items-center gap-2 mb-4">
      <a routerLink="/members" class="btn btn-sm btn-outline-secondary">
        <i class="bi bi-arrow-left"></i>
      </a>
      <div>
        <h4 class="mb-0 fw-bold">{{ isEdit ? 'Edit Member' : 'Add Member' }}</h4>
        <small class="text-muted">{{ isEdit ? 'Update member details' : 'Register a new library member' }}</small>
      </div>
    </div>

    <div class="row justify-content-center">
      <div class="col-lg-6">
        <div class="card shadow-sm border-0">
          <div class="card-body p-4">
            <form [formGroup]="form" (ngSubmit)="submit()">
              <div class="row g-3">

                <div class="col-12">
                  <label class="form-label">Full Name <span class="text-danger">*</span></label>
                  <input class="form-control" formControlName="name" placeholder="e.g. Alice Johnson"
                         [class.is-invalid]="invalid('name')">
                  <div class="invalid-feedback">{{ error('name') }}</div>
                </div>

                <div class="col-12">
                  <label class="form-label">Email Address <span class="text-danger">*</span></label>
                  <input type="email" class="form-control" formControlName="email"
                         placeholder="e.g. alice@example.com"
                         [class.is-invalid]="invalid('email')">
                  <div class="invalid-feedback">{{ error('email') }}</div>
                </div>

                <div class="col-12">
                  <label class="form-label">Phone Number <span class="text-danger">*</span></label>
                  <input class="form-control" formControlName="phone" placeholder="e.g. +1234567890"
                         [class.is-invalid]="invalid('phone')">
                  <div class="invalid-feedback">{{ error('phone') }}</div>
                </div>

              </div>

              <div class="d-flex gap-2 mt-4">
                <button type="submit" class="btn btn-primary" [disabled]="form.invalid || submitting">
                  @if (submitting) {
                    <span class="spinner-border spinner-border-sm me-1"></span>
                  }
                  {{ isEdit ? 'Update Member' : 'Register Member' }}
                </button>
                <a routerLink="/members" class="btn btn-outline-secondary">Cancel</a>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  `
})
export class MemberFormComponent implements OnInit {
  private fb        = inject(FormBuilder);
  private memberSvc = inject(MemberService);
  private toast     = inject(ToastService);
  private router    = inject(Router);
  private route     = inject(ActivatedRoute);

  isEdit     = false;
  submitting = false;
  memberId: number | null = null;

  form = this.fb.group({
    name:  ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    phone: ['', [Validators.required, Validators.pattern(/^\+?[0-9]{10,15}$/)]]
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEdit   = true;
      this.memberId = +id;
      this.memberSvc.getById(this.memberId).subscribe(m => {
        this.form.patchValue({ name: m.name, email: m.email, phone: m.phone });
      });
    }
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.submitting = true;
    const payload = this.form.getRawValue() as any;

    const obs = this.isEdit
      ? this.memberSvc.update(this.memberId!, payload)
      : this.memberSvc.create(payload);

    obs.subscribe({
      next: () => {
        this.toast.success(`Member ${this.isEdit ? 'updated' : 'registered'} successfully`);
        this.router.navigate(['/members']);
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
    if (c.errors['minlength'])  return `Minimum ${c.errors['minlength'].requiredLength} characters`;
    if (c.errors['maxlength'])  return `Max ${c.errors['maxlength'].requiredLength} characters`;
    if (c.errors['email'])      return 'Enter a valid email address';
    if (c.errors['pattern'])    return 'Phone must be 10–15 digits, optionally prefixed with +';
    return 'Invalid value';
  }
}
