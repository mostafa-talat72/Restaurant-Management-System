import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { getOrderActions, trackByActionLabel } from 'src/config/order-actions.config';
import { Order } from 'src/model/order';
import { OrderAction } from 'src/model/order-action';
import { TaskDecision } from 'src/model/task-decision';
import { OrderService } from 'src/service/order.service';
import { StyleService } from 'src/service/style.service';

@Component({
  selector: 'app-order-details',
  templateUrl: './order-details.component.html',
  styleUrls: ['./order-details.component.css']
})
export class OrderDetailsComponent implements OnInit{

  order: Order | null = null;
  messageError: string | null = null;
  isSubmitting = false;
  readonly trackByAction = trackByActionLabel;

  ngOnInit(): void {
    let isIdExist = this.activatedRoute.snapshot.paramMap.has('id');
    if(isIdExist){
      let id = Number(this.activatedRoute.snapshot.paramMap.get('id'));
      this.getOrderDetails(id);
    }
  }

  constructor(private orderService: OrderService,
      private activatedRoute: ActivatedRoute,
      private styleService: StyleService
      ) {  }


  getOrderDetails(id: number): void {
    this.orderService.getOrderDetails(id).subscribe(
      successResponse => {
        this.order = successResponse;
      },
      errorResponse => {
        this.messageError = errorResponse?.error?.message || 'Unable to load order details.';
      }
    );
  }

  getStatusStyle(statusCode: string): string {
    return this.styleService.getStatusStyle(statusCode);
  }

  getActions(statusCode: string): OrderAction[] {
    return getOrderActions(statusCode);
  }


  completeTask(orderId: number, decision?: boolean): void {
    if (this.isSubmitting) {
      return;
    }

    this.isSubmitting = true;
    this.messageError = null;

    const taskDecision = decision === undefined ? undefined : new TaskDecision(decision);

    this.orderService.completeTask(orderId, taskDecision).subscribe(
      successResponse => {
        this.isSubmitting = false;
        this.order = successResponse;
      },
      errorResponse => {
        this.isSubmitting = false;
        this.messageError = errorResponse?.error?.message || 'Unable to complete the task.';
      }
    );
  }
}
