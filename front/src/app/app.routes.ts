import { Routes } from '@angular/router';
import { Login } from './login/login';
import { Dashboard } from './dashboard/dashboard';
import { Register } from './register/register';
import { Profile } from './profile/profile';
import { AdminUsers } from './admin-users/admin-users';
import { ManageTravel } from './manage-travel/manage-travel';
import { ManagePayment } from './manage-payment/manage-payment';
import { NotFound } from './not-found/not-found';
import { AuthGuard } from './guards/auth.guard';
import { AdminDashboard } from './admin-dashboard/admin-dashboard';

import { PaymentSuccess } from './payment-success/payment-success';
import { CheckoutComponent } from './checkout/checkout';
import { AdminReport } from './admin-report/admin-report';
import { AdminFeedback } from './admin-feedback/admin-feedback';
import { ManageBookings } from './manage-bookings/manage-bookings';
import { ManagerDashboard } from './manager-dashboard/manager-dashboard';

export const routes: Routes = [

  { path: '', redirectTo: 'login', pathMatch: 'full' },

  { path: 'login', component: Login },
  { path: 'register', component: Register },

  { path: 'dashboard', component: Dashboard, canActivate: [AuthGuard] },
  { path: 'profile', component: Profile, canActivate: [AuthGuard] },

  // 🧾 CHECKOUT FLOW
  {
    path: 'checkout/:travelId',
    component: CheckoutComponent,
    canActivate: [AuthGuard],
  },
  {
    path: 'checkout/:travelId',
    component: CheckoutComponent,
    canActivate: [AuthGuard],
  },

  // 💳 PAYMENT RESULT PAGES
  {
    path: 'payment-success',
    component: PaymentSuccess,
    canActivate: [AuthGuard],
  },
  {
    path: 'manage-bookings',
    component: ManageBookings,
    canActivate: [AuthGuard],
  },
  // {
  //   path: 'payment-cancel',
  //   component: PaymentCancel,
  //   canActivate: [AuthGuard],
  // },

  // ADMIN
  {
    path: 'admin-users',
    component: AdminUsers,
    canActivate: [AuthGuard],
    data: { role: 'ADMIN' },
  },
  {
    path: 'admin-dashboard',
    component: AdminDashboard,
    canActivate: [AuthGuard],
    data: { role: 'ADMIN' },
  },
  {
    path: 'admin-report',
    component: AdminReport,
    canActivate: [AuthGuard],
    data: { role: 'ADMIN' },
  },

  {
    path: 'manage-travel',
    component: ManageTravel,
    canActivate: [AuthGuard],
    data: { roles: ['ADMIN', 'TRAVEL_MANAGER'] },
  },
  {
    path: 'admin-feedback',
    component: AdminFeedback,
    canActivate: [AuthGuard],
    data: { roles: ['ADMIN', 'TRAVEL_MANAGER'] },
  },

  {
    path: 'manage-payment',
    component: ManagePayment,
    canActivate: [AuthGuard],
    data: { role: 'ADMIN' },
  },
  // TRAVEL_MANAGER
  {
    path: 'manager-dashboard',
    component: ManagerDashboard,
    canActivate: [AuthGuard],
    data: { role: 'TRAVEL_MANAGER' },
  },

  { path: '**', component: NotFound }
];