import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';

import { FeedbackService } from '../services/feedback.service';
import { TravelService } from '../services/travel.service';
import { forkJoin, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';

@Component({
  selector: 'app-admin-feedback',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-feedback.html',
  styleUrls: ['./admin-feedback.scss']
})
export class AdminFeedback implements OnInit {

  feedbacks: any[] = [];
  loading = false;

  constructor(
    private feedbackService: FeedbackService,
    private travelService: TravelService
  ) {}

  ngOnInit(): void {
    this.loadFeedbacks();
  }

  // ================= LOAD =================
  loadFeedbacks(): void {
    this.loading = true;

    this.feedbackService.getAllFeedbacks().subscribe({
      next: (data) => {

        if (!data || data.length === 0) {
          this.feedbacks = [];
          this.loading = false;
          return;
        }

        const enriched$ = data.map(f =>
          this.travelService.getTravelById(f.travelId).pipe(
            catchError(() => of(null)),
            map(travel => ({
              ...f,
              travel
            }))
          )
        );

        forkJoin(enriched$).subscribe({
          next: (result) => {
            this.feedbacks = result;
            this.loading = false;
          },
          error: () => {
            this.feedbacks = data.map(f => ({ ...f, travel: null }));
            this.loading = false;
          }
        });
      },

      error: () => {
        alert('Failed to load feedbacks');
        this.loading = false;
      }
    });
  }

  // ================= ANALYTICS =================
  getAverageRating(): number {
    if (!this.feedbacks.length) return 0;

    const sum = this.feedbacks.reduce((a, b) => a + (b.rating || 0), 0);
    return sum / this.feedbacks.length;
  }

  getStar(rating: number): string {
    return '⭐'.repeat(rating || 0);
  }
}