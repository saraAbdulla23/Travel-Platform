import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';

import { TravelService } from '../services/travel.service';
import { BookingService } from '../services/booking.service';
import { Travel } from '../services/travel.model';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './checkout.html',
  styleUrls: ['./checkout.scss']
})
export class CheckoutComponent implements OnInit {

  travel?: Travel;
  travelId = 0;
  loading = false;

  constructor(
    private route: ActivatedRoute,
    private travelService: TravelService,
    private bookingService: BookingService
  ) {}

  ngOnInit(): void {

    const id = this.route.snapshot.paramMap.get('travelId');

    this.travelId = id ? Number(id) : 0;

    if (!this.travelId || isNaN(this.travelId)) {
      console.error('Invalid travelId');
      return;
    }

    this.loadTravel();
  }

  // ================= LOAD =================
  loadTravel(): void {

    this.loading = true;

    this.travelService.getTravelById(this.travelId).subscribe({
      next: (data) => {
        this.travel = data || undefined;
        this.loading = false;
      },
      error: (err) => {
        console.error("❌ Load travel error:", err);
        alert('Failed to load travel');
        this.loading = false;
      }
    });
  }

  // ================= PAYMENT =================
  payNow(provider: 'PAYPAL' | 'STRIPE'): void {

    if (!this.travel) {
      alert('Travel not loaded');
      return;
    }

    if ((this.travel.capacity ?? 0) <= 0) {
      alert('No seats available');
      return;
    }

    this.loading = true;

    this.bookingService.subscribe(this.travelId, provider).subscribe({
      next: (res: any) => {

        console.log("🔥 PAYMENT RESPONSE:", res);

        if (res?.approvalUrl) {
          window.location.href = res.approvalUrl;
        } else {
          alert('Payment link missing');
          this.loading = false;
        }
      },
      error: (err) => {
        console.error("❌ Payment error:", err);
        alert('Payment failed');
        this.loading = false;
      }
    });
  }
}