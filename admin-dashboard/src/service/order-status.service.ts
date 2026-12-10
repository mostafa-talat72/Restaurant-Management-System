import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { OrderStatus } from 'src/model/order-status';

@Injectable({
  providedIn: 'root'
})
export class OrderStatusService {

    private baseUrl: string = 'http://localhost:8085/order-status';

  constructor(private http: HttpClient) { }

  getOrderStatusOfUser():Observable<OrderStatus[]> {
    return this.http.get<OrderStatus[]>(`${this.baseUrl}/order-status-of-user`);
  }
}
