import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { TokenStorageService } from './token-storage.service';
import { Report } from './report.model';

@Injectable({
  providedIn: 'root'
})
export class ReportService {

  private readonly API_URL = 'http://localhost:8087/api/reports';

  constructor(
    private http: HttpClient,
    private tokenStore: TokenStorageService
  ) {}

  // ================= AUTH =================
  private getAuthHeaders(): HttpHeaders {
    const token = this.tokenStore.getToken();

    return new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  // ================= CREATE REPORT =================
  createReport(data: Report): Observable<Report> {
    return this.http.post<Report>(this.API_URL, data, {
      headers: this.getAuthHeaders()
    });
  }

  // ================= GET ALL REPORTS =================
  getAllReports(): Observable<Report[]> {
    return this.http.get<Report[]>(this.API_URL, {
      headers: this.getAuthHeaders()
    });
  }

  // ================= GET SINGLE REPORT =================
  getReportById(id: number): Observable<Report> {
    return this.http.get<Report>(`${this.API_URL}/${id}`, {
      headers: this.getAuthHeaders()
    });
  }

  // ================= UPDATE REPORT =================
  updateReport(id: number, data: Report): Observable<Report> {
    return this.http.put<Report>(`${this.API_URL}/${id}`, data, {
      headers: this.getAuthHeaders()
    });
  }

  // ================= DELETE REPORT =================
  deleteReport(id: number): Observable<string> {
    return this.http.delete(`${this.API_URL}/${id}`, {
      headers: this.getAuthHeaders(),
      responseType: 'text'
    });
  }

  // ================= FILTER BY STATUS (FIXED SAFETY) =================
  filterByStatus(status: string): Observable<Report[]> {

    const normalized = status?.trim();

    const params = new HttpParams().set('status', normalized);

    return this.http.get<Report[]>(
      `${this.API_URL}/filter/status`,
      {
        headers: this.getAuthHeaders(),
        params
      }
    );
  }

  // ================= FILTER BY TYPE (FIXED SAFETY + MATCH BACKEND) =================
  filterByReportType(reportType: string): Observable<Report[]> {

    const normalized = reportType?.trim();

    const params = new HttpParams().set('reportType', normalized);

    return this.http.get<Report[]>(
      `${this.API_URL}/filter/type`,
      {
        headers: this.getAuthHeaders(),
        params
      }
    );
  }
}