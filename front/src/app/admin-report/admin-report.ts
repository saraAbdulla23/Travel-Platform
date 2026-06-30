import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';

import { ReportService } from '../services/report.service';
import { Report } from '../services/report.model';

@Component({
  selector: 'app-admin-reports',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatSelectModule,
    MatInputModule
  ],
  templateUrl: './admin-report.html',
  styleUrls: ['./admin-report.scss']
})
export class AdminReport implements OnInit {

  reports: Report[] = [];
  filteredReports: Report[] = [];

  loading = false;
  errorMessage = '';

  statusFilter = '';
  typeFilter = '';

  selectedStatus: Record<number, string> = {};
  assignedUser: Record<number, number> = {};

  // dynamically detected types
  availableTypes: string[] = [];

  constructor(private reportService: ReportService) {}

  ngOnInit(): void {
    this.loadReports();
  }

  // ================= LOAD =================
  loadReports(): void {
    this.loading = true;

    this.reportService.getAllReports().subscribe({
      next: (data) => {
        this.reports = data;
        this.filteredReports = data;

        // 🔥 extract unique cleaned types
        this.availableTypes = [
          ...new Set(
            data.map(r => this.normalizeType(r.reportType))
          )
        ];

        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Failed to load reports';
        this.loading = false;
      }
    });
  }

  // ================= NORMALIZERS =================
  private normalizeType(type: any): string {
    return (type ?? '')
      .toString()
      .toUpperCase()
      .replace('TYPE:', '')
      .trim();
  }

  private normalizeStatus(status: any): string {
    return (status ?? '')
      .toString()
      .toUpperCase()
      .trim();
  }

  // ================= FILTERS (FIXED) =================
  applyFilters(): void {

    let data = [...this.reports];

    // STATUS FILTER
    if (this.statusFilter) {
      data = data.filter(r =>
        this.normalizeStatus(r.status) === this.statusFilter
      );
    }

    // TYPE FILTER (🔥 BULLETPROOF)
    if (this.typeFilter) {
      data = data.filter(r =>
        this.normalizeType(r.reportType) === this.typeFilter
      );
    }

    this.filteredReports = data;
  }

  // ================= STATUS UPDATE =================
  updateStatus(report: Report): void {

    const updated: Report = {
      ...report,
      status: this.selectedStatus[report.id!]
    };

    this.reportService.updateReport(report.id!, updated).subscribe({
      next: () => this.loadReports(),
      error: () => alert('Failed to update status')
    });
  }

  // ================= ASSIGN USER =================
  assignUser(report: Report): void {

    const updated: Report = {
      ...report,
      assignedUserId: this.assignedUser[report.id!]
    };

    this.reportService.updateReport(report.id!, updated).subscribe({
      next: () => this.loadReports(),
      error: () => alert('Failed to assign user')
    });
  }

  // ================= DELETE =================
  deleteReport(report: Report): void {

    if (!confirm('Delete this report?')) return;

    this.reportService.deleteReport(report.id!).subscribe({
      next: () => this.loadReports(),
      error: () => alert('Delete failed')
    });
  }
}