import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  ReactiveFormsModule,
  FormBuilder,
  Validators,
  FormGroup
} from '@angular/forms';

import { MatCardModule } from '@angular/material/card';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';

import { PaymentMethodService } from '../services/payment-method.service';
import { PaymentMethod } from '../services/payment-method.model';
import { finalize } from 'rxjs/operators';

@Component({
  selector: 'app-manage-payment',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatInputModule,
    MatButtonModule,
    MatFormFieldModule,
    MatSelectModule
  ],
  templateUrl: './manage-payment.html',
  styleUrls: ['./manage-payment.scss']
})
export class ManagePayment implements OnInit {

  paymentMethods: PaymentMethod[] = [];
  loading = false;
  errorMessage = '';
  selectedPayment: PaymentMethod | null = null;

  form: FormGroup;

  constructor(
    private paymentService: PaymentMethodService,
    private fb: FormBuilder
  ) {
    this.form = this.fb.group({
      methodType: ['', Validators.required],
      provider: ['', Validators.required],
      isDefault: [false, Validators.required]
    });
  }

  ngOnInit(): void {
    this.fetchPayments();
  }

  // ================= FETCH =================
  fetchPayments(): void {
    this.loading = true;
    this.errorMessage = '';

    this.paymentService.getAllPaymentMethods()
      .pipe(finalize(() => this.loading = false))
      .subscribe({
        next: (res) => this.paymentMethods = res,
        error: () => this.errorMessage = 'Failed to fetch payment methods'
      });
  }

  // ================= SELECT =================
  selectPayment(pm: PaymentMethod): void {
    this.selectedPayment = pm;

    this.form.patchValue({
      methodType: pm.methodType,
      provider: pm.provider,
      isDefault: pm.isDefault
    });
  }

  // ================= CLEAR =================
  clearSelection(): void {
    this.selectedPayment = null;

    this.form.reset({
      methodType: '',
      provider: '',
      isDefault: false
    });
  }

  // ================= SAVE =================
  savePayment(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const data: PaymentMethod = this.form.value;

    if (this.selectedPayment?.id) {
      this.paymentService.updatePaymentMethod(this.selectedPayment.id, data)
        .subscribe({
          next: () => {
            this.fetchPayments();
            this.clearSelection();
          },
          error: () => this.errorMessage = 'Failed to update payment method'
        });
    } else {
      this.paymentService.createPaymentMethod(data)
        .subscribe({
          next: () => {
            this.fetchPayments();
            this.clearSelection();
          },
          error: () => this.errorMessage = 'Failed to create payment method'
        });
    }
  }

  // ================= DELETE =================
  deletePayment(pm: PaymentMethod): void {
    if (!pm.id) return;

    if (!confirm('Delete this payment method?')) return;

    this.paymentService.deletePaymentMethod(pm.id).subscribe({
      next: () => this.fetchPayments(),
      error: () => this.errorMessage = 'Failed to delete payment method'
    });
  }
}