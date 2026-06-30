import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, Validators, FormGroup } from '@angular/forms';

import { MatCardModule } from '@angular/material/card';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';

import { TravelService } from '../services/travel.service';
import { Travel } from '../services/travel.model';
import { finalize } from 'rxjs/operators';
import { travelDateValidator } from '../validators/travel.validators';

@Component({
  selector: 'app-manage-travel',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatCardModule,
    MatInputModule,
    MatButtonModule,
    MatFormFieldModule
  ],
  templateUrl: './manage-travel.html',
  styleUrls: ['./manage-travel.scss']
})
export class ManageTravel implements OnInit {

  travels: Travel[] = [];
  loading = false;
  errorMessage = '';
  selectedTravel: Travel | null = null;

  form: FormGroup;

  constructor(
    private travelService: TravelService,
    private fb: FormBuilder
  ) {

    this.form = this.fb.group({
      startDate: ['', Validators.required],
      endDate: ['', Validators.required],

      location: ['', Validators.required],
      price: [0, [Validators.required, Validators.min(0)]],
      capacity: [1, [Validators.required, Validators.min(1)]],

      accommodation: [''],
      transportation: [''],

      destinations: [''],
      activities: ['']
    }, {
      validators: travelDateValidator
    });
  }

  ngOnInit(): void {
    this.fetchTravels();
  }

  // ================= SECURITY HELPERS =================

  private sanitizeString(value: any): string {
    if (!value) return '';

    return String(value)
      .replace(/<script.*?>.*?<\/script>/gi, '')
      .replace(/javascript:/gi, '')
      .trim();
  }

  private sanitizeList(value: string): string[] {
    if (!value) return [];

    return value
      .split(',')
      .map(v => this.sanitizeString(v))
      .filter(v => v.length > 0);
  }

  // ================= FETCH =================
  fetchTravels(): void {

    this.loading = true;
    this.errorMessage = '';

    this.travelService.getAllTravels()
      .pipe(finalize(() => this.loading = false))
      .subscribe({
        next: (data) => this.travels = data ?? [],
        error: () => this.errorMessage = 'Failed to fetch travels'
      });
  }

  // ================= SELECT =================
  selectTravel(travel: Travel): void {

    this.selectedTravel = travel;

    this.form.patchValue({
      ...travel,
      destinations: travel.destinations?.join(', ') || '',
      activities: travel.activities?.join(', ') || ''
    });
  }

  // ================= CLEAR =================
  clearSelection(): void {

    this.selectedTravel = null;

    this.form.reset({
      startDate: '',
      endDate: '',
      location: '',
      price: 0,
      capacity: 1,
      accommodation: '',
      transportation: '',
      destinations: '',
      activities: ''
    });
  }

  // ================= CALCULATE DURATION =================
  private calculateDuration(start: string, end: string): number {

    const s = new Date(start);
    const e = new Date(end);

    const diff = e.getTime() - s.getTime();

    return diff > 0 ? Math.floor(diff / (1000 * 60 * 60 * 24)) + 1 : 0;
  }

  // ================= SAVE =================
  saveTravel(): void {

    if (this.form.invalid) {
      this.errorMessage = 'Fix form errors first';
      return;
    }

    const v = this.form.value;

    const payload: Travel = {
      startDate: v.startDate,
      endDate: v.endDate,
      duration: this.calculateDuration(v.startDate, v.endDate),

      location: this.sanitizeString(v.location),
      price: v.price,
      capacity: v.capacity,

      accommodation: this.sanitizeString(v.accommodation),
      transportation: this.sanitizeString(v.transportation),

      destinations: this.sanitizeList(v.destinations),
      activities: this.sanitizeList(v.activities)
    };

    if (this.selectedTravel?.id) {

      this.travelService.updateTravel(this.selectedTravel.id, payload)
        .subscribe({
          next: () => {
            this.fetchTravels();
            this.clearSelection();
          },
          error: () => this.errorMessage = 'Update failed'
        });

    } else {

      this.travelService.createTravel(payload)
        .subscribe({
          next: () => {
            this.fetchTravels();
            this.clearSelection();
          },
          error: () => this.errorMessage = 'Create failed'
        });
    }
  }

  // ================= DELETE =================
  deleteTravel(travel: Travel): void {

    if (!travel.id) return;
    if (!confirm('Delete this travel?')) return;

    this.travelService.deleteTravel(travel.id)
      .subscribe({
        next: () => this.fetchTravels(),
        error: () => this.errorMessage = 'Delete failed'
      });
  }
}