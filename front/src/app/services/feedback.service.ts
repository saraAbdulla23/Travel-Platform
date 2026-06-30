import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

import { TokenStorageService } from './token-storage.service';

@Injectable({
  providedIn: 'root'
})
export class FeedbackService {

  private readonly API_URL = 'http://localhost:8087/api/feedbacks';

  constructor(
    private http: HttpClient,
    private tokenStore: TokenStorageService
  ) {}

  // ================= AUTH =================
  private getAuthHeaders(): HttpHeaders {
    const token = this.tokenStore.getToken();

    return new HttpHeaders({
      Authorization: token ? `Bearer ${token}` : ''
    });
  }

  // =====================================================
  // ================= ADMIN =============================
  // =====================================================

  // FIXED: expects backend GET /api/feedbacks
  getAllFeedbacks(): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.API_URL}`,
      { headers: this.getAuthHeaders() }
    );
  }

  // =====================================================
  // ================= USER ACTIONS =======================
  // =====================================================

  createFeedback(data: {
    travelId: number;
    rating: number;
    comment: string;
  }): Observable<any> {
    return this.http.post<any>(
      this.API_URL,
      data,
      { headers: this.getAuthHeaders() }
    );
  }

  updateFeedback(feedbackId: number, data: any): Observable<any> {
    return this.http.put<any>(
      `${this.API_URL}/${feedbackId}`,
      data,
      { headers: this.getAuthHeaders() }
    );
  }

  deleteFeedback(feedbackId: number): Observable<string> {
    return this.http.delete(
      `${this.API_URL}/${feedbackId}`,
      {
        headers: this.getAuthHeaders(),
        responseType: 'text'
      }
    );
  }

  // =====================================================
  // ================= TRAVEL ============================
  // =====================================================

  getByTravel(travelId: number): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.API_URL}/travel/${travelId}`,
      { headers: this.getAuthHeaders() }
    );
  }

  getTravelRating(travelId: number): Observable<any> {
    return this.http.get<any>(
      `${this.API_URL}/travel/${travelId}/rating`,
      { headers: this.getAuthHeaders() }
    );
  }

  // =====================================================
  // ================= MANAGER ===========================
  // =====================================================

  getByManager(managerId: number): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.API_URL}/manager/${managerId}`,
      { headers: this.getAuthHeaders() }
    );
  }

  getManagerRating(managerId: number): Observable<any> {
    return this.http.get<any>(
      `${this.API_URL}/manager/${managerId}/rating`,
      { headers: this.getAuthHeaders() }
    );
  }

  // =====================================================
  // ================= USER ==============================
  // =====================================================

  getMyFeedbacks(): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.API_URL}/me`,
      { headers: this.getAuthHeaders() }
    );
  }

  // =====================================================
  // ================= ANALYTICS =========================
  // =====================================================

  getTravelRatings(): Observable<any> {
    return this.http.get<any>(
      `${this.API_URL}/internal/travel-ratings`,
      { headers: this.getAuthHeaders() }
    );
  }

  getManagerRatings(): Observable<any> {
    return this.http.get<any>(
      `${this.API_URL}/internal/manager-ratings`,
      { headers: this.getAuthHeaders() }
    );
  }
}