import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { BookingService } from '../services/booking.service';
import { FeedbackService } from '../services/feedback.service';
import { TravelService } from '../services/travel.service';

@Component({
  selector: 'app-manage-bookings',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './manage-bookings.html',
  styleUrls: ['./manage-bookings.scss']
})
export class ManageBookings implements OnInit {

  bookings: any[] = [];
  loading = false;

  ratings: Record<number, number> = {};
  comments: Record<number, string> = {};

  constructor(
    private bookingService: BookingService,
    private feedbackService: FeedbackService,
    private travelService: TravelService
  ) {}

  ngOnInit(): void {
    this.loadBookings();
  }

  // ================= LOAD + ENRICH =================
  loadBookings(): void {

    this.loading = true;

    this.bookingService.getAll().subscribe({
      next: async (data: any[]) => {

        // enrich each booking with travel details
        const enriched = await Promise.all(
          data.map(async (b) => {

            try {
              const travel = await this.travelService
                .getTravelById(b.travelId)
                .toPromise();

              return {
                ...b,
                destination: travel?.destinations?.join(', ') || 'Unknown',
                price: travel?.price ?? 0
              };

            } catch {
              return {
                ...b,
                destination: 'Unknown',
                price: 0
              };
            }
          })
        );

        this.bookings = enriched;
        this.loading = false;
      },
      error: () => {
        alert('Failed to load bookings');
        this.loading = false;
      }
    });
  }

  // ================= CANCEL =================
  cancel(bookingId: number): void {

    if (!confirm('Cancel this booking?')) return;

    this.bookingService.unsubscribe(bookingId).subscribe({
      next: () => this.loadBookings(),
      error: () => alert('Cancel failed')
    });
  }

  // ================= FEEDBACK =================
  sendFeedback(booking: any): void {

    const rating = this.ratings[booking.id];
    const comment = this.comments[booking.id];

    if (!rating) {
      alert('Please select rating');
      return;
    }

    this.feedbackService.createFeedback({
      travelId: booking.travelId,
      rating,
      comment
    }).subscribe({
      next: () => {
        alert('Feedback sent');

        this.comments[booking.id] = '';
        this.ratings[booking.id] = 0;
      },
      error: () => alert('Failed to send feedback')
    });
  }

  // ================= RULE =================
  canGiveFeedback(status: string): boolean {
    return status === 'ACTIVE' || status === 'COMPLETED';
  }
}