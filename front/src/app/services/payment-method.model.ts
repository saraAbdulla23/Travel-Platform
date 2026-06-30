export interface PaymentMethod {
    id?: number;
    methodType: string;
    provider: string;
    isDefault: boolean;
  }