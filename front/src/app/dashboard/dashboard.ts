import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs/operators';
import { Router } from '@angular/router';

import { TravelService } from '../services/travel.service';
import { Travel } from '../services/travel.model';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatAutocompleteModule,
    FormsModule
  ],
  templateUrl: './dashboard.html',
  styleUrls: ['./dashboard.scss'],
})
export class Dashboard implements OnInit {

  travels: Travel[] = [];
  filteredTravels: Travel[] = [];
  suggestions: string[] = [];

  loading = false;
  errorMessage = '';

  searchText = '';
  locationFilter = '';
  maxPrice: number | null = null;
  minDuration: number | null = null;

  private searchTimeout: any;

  constructor(
    private travelService: TravelService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.fetchTravels();
  }

  // ================= LOAD =================
  fetchTravels(): void {
    this.loading = true;
    this.errorMessage = '';

    this.travelService.getAllTravels()
      .pipe(finalize(() => this.loading = false))
      .subscribe({
        next: (data) => {
          this.travels = data || [];
          this.filteredTravels = data || [];
        },
        error: () => this.errorMessage = 'Failed to load travels'
      });
  }

  // ================= SEARCH =================
  onSearchChange(): void {
    clearTimeout(this.searchTimeout);

    this.searchTimeout = setTimeout(() => {

      const keyword = this.searchText?.trim();

      if (!keyword) {
        this.filteredTravels = this.travels;
        this.suggestions = [];
        return;
      }

      // elastic search
      this.travelService.searchElastic(keyword).subscribe({
        next: (data) => this.filteredTravels = data || [],
        error: () => this.applyFilters()
      });

      // autocomplete
      this.travelService.autocomplete(keyword).subscribe({
        next: (data) => this.suggestions = data || [],
        error: () => this.suggestions = []
      });

    }, 300);
  }

  selectSuggestion(value: string): void {
    this.searchText = value;
    this.onSearchChange();
  }

  // ================= FILTER =================
  applyFilters(): void {

    this.filteredTravels = this.travels.filter(t => {

      const search = this.searchText?.toLowerCase() || '';

      const matchesSearch =
        !search ||
        t.location?.toLowerCase().includes(search) ||
        t.destinations?.some(d => d.toLowerCase().includes(search)) ||
        t.activities?.some(a => a.toLowerCase().includes(search)) ||
        t.accommodation?.toLowerCase().includes(search) ||
        t.transportation?.toLowerCase().includes(search);

      const matchesLocation =
        !this.locationFilter ||
        t.location?.toLowerCase().includes(this.locationFilter.toLowerCase());

      const matchesPrice =
        this.maxPrice == null || t.price <= this.maxPrice;

      const matchesDuration =
        this.minDuration == null || t.duration >= this.minDuration;

      return matchesSearch && matchesLocation && matchesPrice && matchesDuration;
    });
  }

  resetFilters(): void {
    this.searchText = '';
    this.locationFilter = '';
    this.maxPrice = null;
    this.minDuration = null;

    this.filteredTravels = this.travels;
    this.suggestions = [];
  }

  // ================= NAV =================
  goToCheckout(travelId: number): void {
    this.router.navigate(['/checkout', travelId]);
  }
}