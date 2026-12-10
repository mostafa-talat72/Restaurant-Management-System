import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';
import { Order } from 'src/model/order';
import { Page } from 'src/model/page';
import { TaskDecision } from 'src/model/task-decision';

@Injectable({
  providedIn: 'root'
})
export class OrderService {
  private baseUrl: string = 'http://localhost:8085/orders';

  constructor(private http: HttpClient) { }

  getPendingOrders(orderStatusCode,page, size):Observable<Page<Order>> {
    return this.http.get<Page<Order>>(`${this.baseUrl}/pending-orders`,{params:{orderStatusCode,page,size}})
          .pipe(
            response => response
          );
  }


  getOrderDetails(id: number): Observable<Order> {
    return this.http.get<Order>(`${this.baseUrl}/order-details/${id}`)
          .pipe(
            response => response
          );
  }

  completeTask(orderId: number, decision?: TaskDecision): Observable<Order> {
    return this.http.post<Order>(`${this.baseUrl}/complete-task/${orderId}`, decision)
          .pipe(
            response => response
          );
  }
}
