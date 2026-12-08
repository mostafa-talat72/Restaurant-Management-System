import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Order } from 'src/model/order';
import { OrderItem } from 'src/model/order-item';
import { OrderService } from 'src/service/order.service';

@Component({
  selector: 'app-card-details',
  templateUrl: './card-details.component.html',
  styleUrls: ['./card-details.component.css']
})
export class CardDetailsComponent implements OnInit {
  order: Order;
  orderQuantity: number = 0;
  orderPrice: number = 0;

  ngOnInit(): void {
    this.order = this.orderService.order;
    this.orderService.orderQuantity.subscribe(value => {
      this.orderQuantity = value;
    });
    this.orderService.orderPrice.subscribe(value => {
      this.orderPrice = value;
    });
  }

  constructor(private orderService: OrderService, private router: Router) { }

  addOrderItem(orderItem: OrderItem){
    this.orderService.addOrderItem(orderItem);
  }

  decrementOrderItem(orderItem: OrderItem){
    this.orderService.decrementOrderItem(orderItem);
  }

  incrementOrderItem(orderItem: OrderItem){
    this.orderService.incrementOrderItem(orderItem);
  }

  removeOrderItem(orderItem: OrderItem){
    this.orderService.removeOrderItem(orderItem);
  }

  createOrder(){
    this.orderService.createOrder(this.order).subscribe(
      successResponse => {
        this.orderService.order = new Order();
        this.orderService.orderQuantity.next(0);
        this.orderService.orderPrice.next(0);
        this.router.navigate(['/order-result'],{state:{success: true, order:successResponse}});
      },errorResponse => {
        this.router.navigate(['/order-result'],{state:{success: false, error:errorResponse.error.message}});
      }
    );
  }
}
