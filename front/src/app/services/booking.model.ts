export interface Booking {
  id: number;
  travelId: number;
  bookingDate: string;
  status: string;

  // payment
  paymentId?: string;
  approvalUrl?: string;   // PayPal or Stripe redirect/clientSecret
  provider?: 'PAYPAL' | 'STRIPE';
}