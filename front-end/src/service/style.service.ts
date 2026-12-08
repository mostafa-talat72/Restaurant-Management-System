import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class StyleService {

  constructor() { }

  getStatusStyle(statusCode: string): string {
    switch (statusCode) {
      case 'CREATED':
        return 'status-created';
      case 'PENDING_SUBMIT':
        return 'status-pending';
      case 'PENDING_KITCHEN_REVIEW':
        return 'status-pending';
      case 'PENDING_PAYMENT':
        return 'status-pending';
      case 'PREPARING':
        return 'status-progress';
      case 'OUT_FOR_DELIVERY':
        return 'status-progress';
      case 'COMPLETED':
        return 'status-completed';
      case 'CANCELLED':
        return 'status-cancelled';
      default:
        return 'status-rejected';
    }
  }
}
