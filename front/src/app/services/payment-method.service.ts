import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PaymentMethod } from './payment-method.model';
import { TokenStorageService } from './token-storage.service';

@Injectable({
  providedIn: 'root',
})
export class PaymentMethodService {

  private readonly API_URL = 'http://localhost:8087/api/payment-methods';

  constructor(
    private http: HttpClient,
    private tokenStore: TokenStorageService
  ) {}

  private getAuthHeaders(): HttpHeaders {
    const token = this.tokenStore.getToken();
    return new HttpHeaders({
      Authorization: `Bearer ${token}`
    });
  }

  // ================= CREATE =================
  createPaymentMethod(data: PaymentMethod): Observable<PaymentMethod> {
    return this.http.post<PaymentMethod>(this.API_URL, data, {
      headers: this.getAuthHeaders()
    });
  }

  // ================= READ =================
  getAllPaymentMethods(): Observable<PaymentMethod[]> {
    return this.http.get<PaymentMethod[]>(this.API_URL, {
      headers: this.getAuthHeaders()
    });
  }

  getPaymentMethodById(id: number): Observable<PaymentMethod> {
    return this.http.get<PaymentMethod>(`${this.API_URL}/${id}`, {
      headers: this.getAuthHeaders()
    });
  }

  // ================= UPDATE =================
  updatePaymentMethod(id: number, data: PaymentMethod): Observable<PaymentMethod> {
    return this.http.put<PaymentMethod>(`${this.API_URL}/${id}`, data, {
      headers: this.getAuthHeaders()
    });
  }

  // ================= DELETE =================
  deletePaymentMethod(id: number): Observable<string> {
    return this.http.delete(`${this.API_URL}/${id}`, {
      headers: this.getAuthHeaders(),
      responseType: 'text'
    });
  }
}