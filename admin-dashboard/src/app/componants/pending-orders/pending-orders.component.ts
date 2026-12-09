import { Component, OnInit } from '@angular/core';
import { Order } from 'src/model/order';
import { Page } from 'src/model/page';
import { OrderService } from 'src/service/order.service';
import { StyleService } from 'src/service/style.service';

// UI-only component.
// Add state, API integration, and handlers here when wiring the pending-orders page.
@Component({
  selector: 'app-pending-orders',
  templateUrl: './pending-orders.component.html',
  styleUrls: ['./pending-orders.component.css']
})
export class PendingOrdersComponent implements OnInit {

  orders: Order[] = [];
  errorMessage: string = '';
  page: number = 1;
  pageSize: number = 10;
  totalPages: number = 1;
  totalElements: number = 0;
  readonly pageSizes: number[] = [2, 5, 10, 20, 50];

  ngOnInit(): void {
    this.loadPendingOrders();
  }


  constructor(private orderService: OrderService, private styleService: StyleService) {}

  loadPendingOrders() {
    this.orderService.getPendingOrders(this.page, this.pageSize).subscribe(
      successResponse => {
        this.setPage(successResponse);
        console.log('Pending orders loaded successfully:', successResponse);
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message || 'Unable to load pending orders.';
        console.error('Error loading pending orders:', errorResponse);
      }
    );
  }

  setPage(page: Page<Order>){
    this.orders = page.content;
    this.totalElements = page.totalElements;
    this.totalPages = page.totalPages;
  }

  getStatusStyle(statusCode: string): string{
    return this.styleService.getStatusStyle(statusCode);
  }

  onPageSizeChange(newPageSize: number): void {
    this.pageSize = newPageSize;
    this.page = 1;
    this.loadPendingOrders();
  }

  onPageChange(newPage: number): void {
    this.page = newPage;
    this.loadPendingOrders();
  }

}
