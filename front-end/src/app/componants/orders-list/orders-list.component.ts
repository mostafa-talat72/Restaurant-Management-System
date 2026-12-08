import { Component, OnInit } from '@angular/core';
import { Order } from 'src/model/order';
import { Page } from 'src/model/page';
import { OrderService } from 'src/service/order.service';
import { StyleService } from 'src/service/style.service';

// Design-only component: static markup + styles, no logic.
// Add your data/state here when you wire it up.
@Component({
  selector: 'app-orders-list',
  templateUrl: './orders-list.component.html',
  styleUrls: ['./orders-list.component.css']
})
export class OrdersListComponent implements OnInit {

  orders: Order[] = [];
  showOrderItems: number | null = null;
  errorMessage: string = '';
  page: number = 1;
  pageSize: number = 10;
  totalPages: number = 1;
  totalElements: number = 0;
  readonly pageSizes: number[] = [2, 5, 10, 20, 50];

  ngOnInit(): void {
    this.getOrders();
  }

  constructor(private orderService: OrderService, private styleService: StyleService) { }

  getOrders(): void {
    this.orderService.getMyOrders(this.page, this.pageSize).subscribe(
      successResponse => this.setPage(successResponse),
      errorResponse => this.errorMessage = errorResponse.error.message
    );
    this.showOrderItems = null;
  }

  getStatusStyle(statusCode: string): string {
    return this.styleService.getStatusStyle(statusCode);
  }

  showItems(orderId: number): void {
    if(this.showOrderItems === orderId) {
      this.showOrderItems = null;
      return;
    }
    this.showOrderItems = orderId;
  }


  private setPage(response: Page<Order>): void {
    this.orders = response.content;
    this.page = response.number + 1;
    this.totalPages = response.totalPages || 1;
    this.totalElements = response.totalElements;
  }

  onPageSizeChange(newPageSize: number): void {
    this.pageSize = newPageSize;
    this.page = 1;
    this.getOrders();
  }

  onPageChange(newPage: number): void {
    this.page = newPage;
    this.getOrders();
  }
}
