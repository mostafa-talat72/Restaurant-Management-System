import { Component, OnInit } from '@angular/core';
import { getOrderActions, trackByActionLabel } from 'src/config/order-actions.config';
import { Order } from 'src/model/order';
import { OrderAction } from 'src/model/order-action';
import { OrderStatus } from 'src/model/order-status';
import { Page } from 'src/model/page';
import { TaskDecision } from 'src/model/task-decision';
import { OrderStatusService } from 'src/service/order-status.service';
import { OrderService } from 'src/service/order.service';
import { StyleService } from 'src/service/style.service';
@Component({
  selector: 'app-pending-orders',
  templateUrl: './pending-orders.component.html',
  styleUrls: ['./pending-orders.component.css']
})
export class PendingOrdersComponent implements OnInit {

  orders: Order[] = [];
  errorMessage: string = '';
  submittingOrderId: number | null = null;
  page: number = 1;
  pageSize: number = 10;
  totalPages: number = 1;
  totalElements: number = 0;
  readonly pageSizes: number[] = [2, 5, 10, 20, 50];
  readonly trackByAction = trackByActionLabel;
  orderStatus: OrderStatus[] = [];
  activeStatusFilter: string = '';

  ngOnInit(): void {
    this.activeStatusFilter = '';
    this.getOrderStatusOfUser();
    this.loadPendingOrders();
  }


  constructor(private orderService: OrderService,private orderStatusService: OrderStatusService,
      private styleService: StyleService) {}

  loadPendingOrders() {
    this.errorMessage = '';

    this.orderService.getPendingOrders(this.activeStatusFilter,this.page, this.pageSize).subscribe(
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

  getActions(statusCode: string): OrderAction[] {
    return getOrderActions(statusCode);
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



  completeTask(orderId: number, decision?: boolean): void {
    if (this.submittingOrderId !== null) {
      return;
    }

    this.submittingOrderId = orderId;
    this.errorMessage = '';

    const taskDecision = decision === undefined ? undefined : new TaskDecision(decision);

    this.orderService.completeTask(orderId, taskDecision).subscribe(
      () => {
        this.submittingOrderId = null;
        this.loadPendingOrders();
      },
      errorResponse => {
        this.submittingOrderId = null;
        this.errorMessage = errorResponse?.error?.message || 'Unable to complete the task.';
      }
    );
  }
  getOrderStatusOfUser(): void {
    this.orderStatusService.getOrderStatusOfUser().subscribe(
      successResponse => {
        this.orderStatus = successResponse;
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message || 'Unable to fetch order status codes.';
      }
    );
  }
}
