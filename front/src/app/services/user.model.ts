export type UserRole = 'ADMIN' | 'USER' | 'TRAVEL_MANAGER';

export interface User {
  id: string;
  name: string;
  email: string;
  role: UserRole;
  avatar?: string;
  address?: string;
}