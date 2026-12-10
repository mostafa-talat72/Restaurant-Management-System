import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Order } from 'src/model/order';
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


  completeTask(orderId: number, decision: boolean){
    const taskDecision = new TaskDecision(decision);

    this.orderService.completeTask(orderId, taskDecision).subscribe(
      successResponse => {
        this.order = successResponse;
      },
      errorResponse => {
        this.messageError = errorResponse?.error?.message || 'Unable to load order details.';
      }
    );

  }
}
