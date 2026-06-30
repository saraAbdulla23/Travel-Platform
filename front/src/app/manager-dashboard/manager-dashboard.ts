import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

import { UserService } from '../services/user.service';
import { TravelService } from '../services/travel.service';

@Component({
  selector: 'app-manager-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './manager-dashboard.html',
  styleUrls: ['./manager-dashboard.scss']
})
export class ManagerDashboard implements OnInit {

  loading = true;

  dashboard: any = {};
  trips: any[] = [];

  constructor(
    private userService: UserService,
    private travelService: TravelService
  ) {}

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {

    this.loading = true;

    let dashboardLoaded = false;
    let tripsLoaded = false;

    // ================= SUMMARY DATA =================
    this.userService.getManagerDashboard().subscribe({
      next: (res) => {
        this.dashboard = res;
        dashboardLoaded = true;
        if (tripsLoaded) this.loading = false;
      },
      error: () => {
        dashboardLoaded = true;
        if (tripsLoaded) this.loading = false;
      }
    });

    // ================= REAL TRAVELS FROM TRAVEL SERVICE =================
    this.travelService.getMyTravels().subscribe({
      next: (travels) => {

        this.trips = (travels || []).map(t => ({
          name: t.location, // or t.title if exists
          income: this.calculateIncome(t),
          travelers: t.capacity || 0
        }));

        tripsLoaded = true;
        if (dashboardLoaded) this.loading = false;
      },
      error: () => {
        this.trips = [];
        tripsLoaded = true;
        if (dashboardLoaded) this.loading = false;
      }
    });
  }

  // ================= SAFE INCOME CALC =================
  private calculateIncome(travel: any): number {
    // fallback logic if backend doesn't provide income
    return (travel.price || 0) * (travel.capacity || 1);
  }
}