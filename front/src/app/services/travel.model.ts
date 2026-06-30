export interface Travel {
  id?: number;

  startDate: string;
  endDate: string;
  duration: number;

  accommodation: string;
  transportation: string;

  destinations: string[];
  activities: string[];

  location: string;
  price: number;

  capacity: number;

  // returned from backend (creator / manager)
  userId?: string;
}