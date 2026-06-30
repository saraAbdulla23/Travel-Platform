export interface Report {

  id?: number;

  title: string;
  description: string;

  reporterId: number;

  status: 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | string;

  assignedUserId?: number;

  createdAt?: string;
  updatedAt?: string;

  // ================= NEW FIELDS =================
  reportType: 'USER_REPORT' | 'CONTENT_REPORT' | string;

  reportedUserId?: number;
  travelContentId?: number;
}