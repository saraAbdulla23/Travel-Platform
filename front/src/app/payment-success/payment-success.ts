import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';
import { TokenStorageService } from '../services/token-storage.service';

@Component({
  selector: 'app-payment-success',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="success-container">
      <h2>Processing Payment...</h2>

      <div *ngIf="loading">Please wait while we confirm your payment.</div>

      <div *ngIf="success" class="success">
        ✅ Payment completed successfully!
      </div>

      <div *ngIf="error" class="error">
        ❌ {{ error }}
      </div>
    </div>
  `,
  styles: [`
    .success-container {
      text-align: center;
      margin-top: 50px;
    }
    .success {
      color: green;
      font-weight: bold;
    }
    .error {
      color: red;
      font-weight: bold;
    }
  `]
})
export class PaymentSuccess implements OnInit {

  loading = true;
  success = false;
  error = '';

  constructor(
    private route: ActivatedRoute,
    private http: HttpClient,
    private tokenStore: TokenStorageService
  ) {}

  private getAuthHeaders(): HttpHeaders {
    const token = this.tokenStore.getToken();
    return new HttpHeaders({
      Authorization: `Bearer ${token}`
    });
  }

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      const paymentId = params['paymentId'];
      const payerId = params['PayerID'];

      if (!paymentId || !payerId) {
        this.loading = false;
        this.error = 'Missing PayPal parameters.';
        return;
      }

      const httpParams = new HttpParams()
        .set('paymentId', paymentId)
        .set('payerId', payerId)
        .set('amount', '10.00');

      this.http.post(
        'http://localhost:8087/api/paypal/execute',
        null,
        {
          params: httpParams,
          headers: this.getAuthHeaders()
        }
      ).subscribe({
        next: () => {
          this.loading = false;
          this.success = true;
        },
        error: (err) => {
          this.loading = false;
          this.error =
            err?.status === 401
              ? 'Unauthorized (token missing or expired)'
              : err?.error?.error || 'Payment execution failed';
        }
      });
    });
  }
}