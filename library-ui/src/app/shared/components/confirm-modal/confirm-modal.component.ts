import { Component, EventEmitter, Input, Output } from '@angular/core';
import { NgClass } from '@angular/common';

@Component({
  selector: 'app-confirm-modal',
  standalone: true,
  imports: [NgClass],
  template: `
    <div class="modal fade show d-block" tabindex="-1" style="background:rgba(0,0,0,0.4)">
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content">
          <div class="modal-header border-0 pb-0">
            <h5 class="modal-title">{{ title }}</h5>
            <button type="button" class="btn-close" (click)="cancel.emit()"></button>
          </div>
          <div class="modal-body text-muted">{{ message }}</div>
          <div class="modal-footer border-0 pt-0">
            <button class="btn btn-outline-secondary btn-sm" (click)="cancel.emit()">Cancel</button>
            <button class="btn btn-sm" [ngClass]="confirmClass" (click)="confirm.emit()">{{ confirmLabel }}</button>
          </div>
        </div>
      </div>
    </div>
  `
})
export class ConfirmModalComponent {
  @Input() title        = 'Confirm';
  @Input() message      = 'Are you sure?';
  @Input() confirmLabel = 'Confirm';
  @Input() confirmClass = 'btn-danger';
  @Output() confirm = new EventEmitter<void>();
  @Output() cancel  = new EventEmitter<void>();
}
