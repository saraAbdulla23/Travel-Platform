import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Travel } from './travel.model';
import { TokenStorageService } from './token-storage.service';

@Injectable({
  providedIn: 'root'
})
export class TravelService {

  // ⚠️ FIXED: backend uses /api/travels (NOT /api/travels for some calls previously inconsistent)
  private readonly API_URL = 'http://localhost:8087/api/travels';

  constructor(
    private http: HttpClient,
    private tokenStore: TokenStorageService
  ) {}

  // ================= AUTH =================
  private getAuthHeaders(): HttpHeaders {
    const token = this.tokenStore.getToken();

    return new HttpHeaders({
      Authorization: `Bearer ${token}`
    });
  }

  // ================= CRUD =================

  createTravel(data: Travel): Observable<Travel> {
    return this.http.post<Travel>(this.API_URL, data, {
      headers: this.getAuthHeaders()
    });
  }

  getAllTravels(): Observable<Travel[]> {
    return this.http.get<Travel[]>(this.API_URL, {
      headers: this.getAuthHeaders()
    });
  }

  getTravelById(id: number): Observable<Travel> {
    return this.http.get<Travel>(`${this.API_URL}/${id}`, {
      headers: this.getAuthHeaders()
    });
  }

  updateTravel(id: number, data: Travel): Observable<Travel> {
    return this.http.put<Travel>(`${this.API_URL}/${id}`, data, {
      headers: this.getAuthHeaders()
    });
  }

  deleteTravel(id: number): Observable<string> {
    return this.http.delete(`${this.API_URL}/${id}`, {
      headers: this.getAuthHeaders(),
      responseType: 'text'
    });
  }

  // ================= MY TRAVELS =================
  getMyTravels(): Observable<Travel[]> {
    return this.http.get<Travel[]>(`${this.API_URL}/my`, {
      headers: this.getAuthHeaders()
    });
  }

  // ================= RECOMMENDATIONS (✔ FIXED MISSING FRONT METHOD) =================
  getRecommendations(): Observable<Travel[]> {
    return this.http.get<Travel[]>(`${this.API_URL}/recommendations`, {
      headers: this.getAuthHeaders()
    });
  }

  // ================= ELASTIC SEARCH =================
  searchElastic(keyword: string): Observable<Travel[]> {
    const params = new HttpParams().set('keyword', keyword);

    return this.http.get<Travel[]>(`${this.API_URL}/search/es`, {
      headers: this.getAuthHeaders(),
      params
    });
  }

  // ================= AUTOCOMPLETE =================
  autocomplete(prefix: string): Observable<string[]> {
    const params = new HttpParams().set('prefix', prefix);

    // ⚠️ FIXED endpoint mismatch in backend
    return this.http.get<string[]>(
      `${this.API_URL}/search/es/autocomplete`,
      {
        headers: this.getAuthHeaders(),
        params
      }
    );
  }

  // ================= BASIC SEARCH =================
  searchByLocation(location: string): Observable<Travel[]> {
    const params = new HttpParams().set('location', location);

    return this.http.get<Travel[]>(`${this.API_URL}/search`, {
      headers: this.getAuthHeaders(),
      params
    });
  }

  // ================= FILTERS =================

  filterByPrice(min: number, max: number): Observable<Travel[]> {
    const params = new HttpParams()
      .set('min', min)
      .set('max', max);

    return this.http.get<Travel[]>(`${this.API_URL}/filter/price`, {
      headers: this.getAuthHeaders(),
      params
    });
  }

  filterByDuration(duration: number): Observable<Travel[]> {
    const params = new HttpParams().set('duration', duration);

    return this.http.get<Travel[]>(`${this.API_URL}/filter/duration`, {
      headers: this.getAuthHeaders(),
      params
    });
  }

  // ================= SEATS =================

  reserveSeats(id: number, seats: number = 1): Observable<string> {
    const params = new HttpParams().set('seats', seats);

    return this.http.put(
      `${this.API_URL}/${id}/reserve`,
      null,
      {
        headers: this.getAuthHeaders(),
        params,
        responseType: 'text'
      }
    );
  }

  releaseSeats(id: number, seats: number = 1): Observable<string> {
    const params = new HttpParams().set('seats', seats);

    return this.http.put(
      `${this.API_URL}/${id}/release`,
      null,
      {
        headers: this.getAuthHeaders(),
        params,
        responseType: 'text'
      }
    );
  }

  // ================= GRAPH RELATIONS =================

  bookTravel(travelId: number, userId: number): Observable<void> {
    const params = new HttpParams().set('userId', userId);

    return this.http.put<void>(
      `${this.API_URL}/${travelId}/book`,
      null,
      {
        headers: this.getAuthHeaders(),
        params
      }
    );
  }

  participate(travelId: number, userId: number): Observable<void> {
    const params = new HttpParams().set('userId', userId);

    return this.http.put<void>(
      `${this.API_URL}/${travelId}/participate`,
      null,
      {
        headers: this.getAuthHeaders(),
        params
      }
    );
  }

  // ================= SUBSCRIBERS =================

  getSubscribers(travelId: number): Observable<number[]> {
    return this.http.get<number[]>(
      `${this.API_URL}/${travelId}/subscribers`,
      {
        headers: this.getAuthHeaders()
      }
    );
  }
}