import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { TokenStorageService } from './token-storage.service';
import { Booking } from './booking.model';

@Injectable({
  providedIn: 'root'
})
export class BookingService {

  private readonly API_URL = 'http://localhost:8087/api/bookings';

  constructor(
    private http: HttpClient,
    private token: TokenStorageService
  ) {}

  // =========================
  // AUTH HEADERS (FIXED SAFE)
  // =========================
  private headers(): HttpHeaders {

    const token = this.token.getToken();

    return new HttpHeaders({
      Authorization: token ? `Bearer ${token}` : ''
    });
  }

  // =========================
  // SUBSCRIBE (PAYPAL / STRIPE)
  // backend: POST /subscribe/{travelId}
  // body: PaymentRequestDTO { provider }
  // =========================
  subscribe(travelId: number, provider: 'PAYPAL' | 'STRIPE'): Observable<Booking> {

    return this.http.post<Booking>(
      `${this.API_URL}/subscribe/${travelId}`,
      { provider },
      {
        headers: this.headers()
      }
    );
  }

  // =========================
  // UNSUBSCRIBE
  // DELETE /unsubscribe/{bookingId}
  // =========================
  unsubscribe(bookingId: number): Observable<string> {

    return this.http.delete(
      `${this.API_URL}/unsubscribe/${bookingId}`,
      {
        headers: this.headers(),
        responseType: 'text'
      }
    );
  }

  // =========================
  // BOOKINGS LISTS
  // =========================

  getActive(): Observable<Booking[]> {
    return this.http.get<Booking[]>(
      `${this.API_URL}/active`,
      { headers: this.headers() }
    );
  }

  getPast(): Observable<Booking[]> {
    return this.http.get<Booking[]>(
      `${this.API_URL}/past`,
      { headers: this.headers() }
    );
  }

  getAll(): Observable<Booking[]> {
    return this.http.get<Booking[]>(
      `${this.API_URL}`,
      { headers: this.headers() }
    );
  }

  // =========================
  // PAYMENT CONFIRMATION (IMPORTANT BACKEND FEATURE)
  // PUT /{bookingId}/confirm-payment
  // =========================
  confirmPayment(bookingId: number): Observable<string> {
    return this.http.put(
      `${this.API_URL}/${bookingId}/confirm-payment`,
      {},
      {
        headers: this.headers(),
        responseType: 'text'
      }
    );
  }

  // =========================
  // VALIDATION CHECK
  // GET /validate?userId&travelId
  // =========================
  validateBooking(userId: string, travelId: number): Observable<boolean> {
    return this.http.get<boolean>(
      `${this.API_URL}/validate`,
      {
        headers: this.headers(),
        params: {
          userId,
          travelId
        }
      }
    );
  }

  // =========================
  // ANALYTICS (ADMIN DASHBOARD USE)
  // =========================

  getRevenueMap(): Observable<Record<number, number>> {
    return this.http.get<Record<number, number>>(
      `${this.API_URL}/internal/revenue-map`,
      { headers: this.headers() }
    );
  }

  getCountMap(): Observable<Record<number, number>> {
    return this.http.get<Record<number, number>>(
      `${this.API_URL}/internal/count-map`,
      { headers: this.headers() }
    );
  }

  getIncomeMap(): Observable<Record<number, number>> {
    return this.http.get<Record<number, number>>(
      `${this.API_URL}/internal/income-map`,
      { headers: this.headers() }
    );
  }

  getMonthlyIncome(month: string): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.API_URL}/internal/income/month`,
      {
        headers: this.headers(),
        params: { month }
      }
    );
  }
}