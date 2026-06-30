import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

import { User } from './user.model';
import { TokenStorageService } from './token-storage.service';

@Injectable({ providedIn: 'root' })
export class UserService {

  private readonly API_URL = 'http://localhost:8087/api/users';
  private readonly ADMIN_API = 'http://localhost:8087/api/users/admin';

  constructor(
    private http: HttpClient,
    private tokenStore: TokenStorageService
  ) {}

  // ================= AUTH HEADER =================
  private getAuthHeaders(): HttpHeaders {
    const token = this.tokenStore.getToken();

    return new HttpHeaders({
      Authorization: `Bearer ${token}`
    });
  }

  // =====================================================
  // ================= SELF SERVICE =======================
  // =====================================================

  getCurrentUser(): Observable<User> {
    return this.http.get<User>(`${this.API_URL}/me`, {
      headers: this.getAuthHeaders()
    });
  }

  updateProfile(data: Partial<User>): Observable<User> {
    return this.http.put<User>(`${this.API_URL}/me`, data, {
      headers: this.getAuthHeaders()
    });
  }

  deleteAccount(): Observable<string> {
    return this.http.delete(`${this.API_URL}/me`, {
      headers: this.getAuthHeaders(),
      responseType: 'text'
    });
  }

  // =====================================================
  // ================= ADMIN USERS ========================
  // =====================================================

  getAllUsers(role?: string): Observable<User[]> {
    const url = role
      ? `${this.API_URL}?role=${role}`
      : this.API_URL;

    return this.http.get<User[]>(url, {
      headers: this.getAuthHeaders()
    });
  }

  getUserById(id: number): Observable<User> {
    return this.http.get<User>(`${this.API_URL}/${id}`, {
      headers: this.getAuthHeaders()
    });
  }

  createUser(user: User): Observable<User> {
    return this.http.post<User>(this.API_URL, user, {
      headers: this.getAuthHeaders()
    });
  }

  updateUser(id: number, user: Partial<User>): Observable<User> {
    return this.http.put<User>(`${this.API_URL}/${id}`, user, {
      headers: this.getAuthHeaders()
    });
  }

  deleteUser(id: number): Observable<string> {
    return this.http.delete(`${this.API_URL}/${id}`, {
      headers: this.getAuthHeaders(),
      responseType: 'text'
    });
  }

  // =====================================================
  // ================= MANAGER ============================
  // =====================================================

  getManagerDashboard(): Observable<any> {
    return this.http.get(`${this.API_URL}/manager/dashboard`, {
      headers: this.getAuthHeaders()
    });
  }

  getManagersList(): Observable<any> {
    return this.http.get(`${this.API_URL}/internal/managers`, {
      headers: this.getAuthHeaders()
    });
  }

  // =====================================================
  // ================= ADMIN ANALYTICS ====================
  // =====================================================

  getAdminDashboard(): Observable<any> {
    return this.http.get(`${this.ADMIN_API}/dashboard`, {
      headers: this.getAuthHeaders()
    });
  }

  getTopManagers(): Observable<any> {
    return this.http.get(`${this.ADMIN_API}/top-managers`, {
      headers: this.getAuthHeaders()
    });
  }

  // =====================================================
  // ================= UTIL ===============================
  // =====================================================

  isLoggedIn(): boolean {
    return !!this.tokenStore.getToken();
  }

  getUserRole(): string | null {
    return this.tokenStore.getUser()?.role || null;
  }

  isAdmin(): boolean {
    return this.getUserRole() === 'ADMIN';
  }

  isManager(): boolean {
    return this.getUserRole()?.includes('MANAGER') || false;
  }
  getManagerTripsStats(): Observable<any> {
    return this.http.get(`${this.API_URL}/manager/trips-stats`, {
      headers: this.getAuthHeaders()
    });
  }
}