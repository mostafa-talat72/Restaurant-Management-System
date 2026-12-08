import { Injectable } from '@angular/core';
import {Order} from "../model/order";
import {Product} from "../model/product";
import {OrderItem} from "../model/order-item";
import { BehaviorSubject, Observable, Subject } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { map } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  order: Order = new Order();
  orderQuantity: Subject<number> = new BehaviorSubject<number>(0);
  orderPrice: Subject<number> = new BehaviorSubject<number>(0);
  private apiUrl: string = 'http://localhost:8085/orders';

  constructor(private http: HttpClient) { }

  addOrderItem(orderItem: OrderItem){
    let existOrderItem: OrderItem | undefined;

    if(this.order.items.length > 0){
      existOrderItem = this.order.items.find(item => item.product.id === orderItem.product.id);
    }

    if(existOrderItem !== undefined){
      existOrderItem.quantity++;
    }else{
      this.order.items.push(orderItem);
    }
    this.calculateTotals();
  }



  incrementOrderItem(orderItem: OrderItem){
    orderItem.quantity++;
    this.calculateTotals();
  }

  decrementOrderItem(orderItem: OrderItem){
    if(orderItem.quantity > 1){
      orderItem.quantity--;
    }else{
      this.removeOrderItem(orderItem);
    }
    this.calculateTotals();
  }

  removeOrderItem(orderItem: OrderItem){
    this.order.items = this.order.items.filter(item => item.product.id !== orderItem.product.id);
    this.calculateTotals();
  }

  calculateTotals(){
    let orderQuantity = 0;
    let orderPrice = 0;
    this.order.items.forEach(item => {
      orderQuantity +=item.quantity;
      orderPrice += item.quantity * item.product.price;
    });
    this.orderQuantity.next(orderQuantity);
    this.orderPrice.next(orderPrice);
  }
  createOrder(order: Order): Observable<Order>{
    const requestDTO = {
      items: order.items.map(item => ({productId: item.product.id, quantity: item.quantity}))
    }

    return this.http.post<Order>(this.apiUrl, requestDTO).pipe(
      map(
        response => response
      )
    );
  }

  getMyOrders(page, size): Observable<any>{
    return this.http.get<any>(`${this.apiUrl}/my-orders`, { params: { page, size } }).pipe(
      map(
        response => response
      )
    );
  }
}
