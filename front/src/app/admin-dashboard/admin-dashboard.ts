import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UserService } from '../services/user.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true, // ✅ REQUIRED if you're using standalone
  imports: [CommonModule], // ✅ THIS LINE FIXES ngIf, ngFor, pipes
  templateUrl: './admin-dashboard.html',
  styleUrls: ['./admin-dashboard.scss']
})
export class AdminDashboard implements OnInit {

  loading = true;

  dashboard: any = {};
  managers: any[] = [];

  constructor(private userService: UserService) {}

  ngOnInit(): void {
    this.loadData();
  }

  loadData() {
    this.loading = true;

    this.userService.getAdminDashboard().subscribe({
      next: (res) => this.dashboard = res
    });

    this.userService.getTopManagers().subscribe({
      next: (res) => {
        this.managers = res;
        this.loading = false;
      }
    });
  }

  // 🔥 helper for ranking badge
  getRankLabel(index: number): string {
    if (index === 0) return '🥇 Top Performer';
    if (index === 1) return '🥈 Strong Performer';
    if (index === 2) return '🥉 Rising Star';
    return '#'+(index + 1);
  }
}