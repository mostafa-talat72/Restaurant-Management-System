import {Component} from '@angular/core';

// UI-only pending-orders board.
// The rows below are static sample data so the design renders without a backend.
// Replace `orders` with your API data and fill loadOrders() when you wire it.
@Component({
  selector: 'app-pending-orders',
  templateUrl: './pending-orders.component.html',
  styleUrls: ['./pending-orders.component.css']
})
export class PendingOrdersComponent {

  orders: any[] = [
    {
      orderRef: 'ORD-1-120126182456',
      user: 'mostafa',
      createdAt: '2026-12-01T16:24:56.286Z',
      totalQuantity: 10,
      totalPrice: 440,
      orderStatus: {code: 'PENDING_KITCHEN_REVIEW'}
    },
    {
      orderRef: 'ORD-2-120126183501',
      user: 'sara',
      createdAt: '2026-12-01T16:35:01.000Z',
      totalQuantity: 3,
      totalPrice: 210,
      orderStatus: {code: 'PENDING_PAYMENT'}
    },
    {
      orderRef: 'ORD-3-120126184212',
      user: 'ahmed',
      createdAt: '2026-12-01T16:42:12.000Z',
      totalQuantity: 5,
      totalPrice: 315,
      orderStatus: {code: 'PREPARING'}
    },
    {
      orderRef: 'ORD-4-120126185830',
      user: 'mona',
      createdAt: '2026-12-01T16:58:30.000Z',
      totalQuantity: 2,
      totalPrice: 120,
      orderStatus: {code: 'OUT_FOR_DELIVERY'}
    }
  ];

  errorMessage = '';
  loading = false;

  loadOrders(): void {
    // UI only: call your order service here (refresh / retry buttons).
  }

  // Presentation only: maps a status code to its badge style class.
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
