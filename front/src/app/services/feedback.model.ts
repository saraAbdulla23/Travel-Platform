export interface Feedback {
    id?: number;
  
    userId: string;
    travelId: number;
  
    rating: number; // 1–5
    comment: string;
  
    createdAt?: string;
    updatedAt?: string;
  }