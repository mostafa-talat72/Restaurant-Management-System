import {Component, OnInit} from '@angular/core';
import {BehaviorSubject} from "rxjs";
import {OrderService} from "../../../service/order.service";

@Component({
  selector: 'app-card',
  templateUrl: './card.component.html',
  styleUrls: ['./card.component.css']
})

export class CardComponent implements OnInit{

  orderQuantity: number = 0;
  orderPrice: number = 0;

  ngOnInit(): void {
    this.orderService.orderQuantity.subscribe(value => {
      this.orderQuantity = value;
    });
    this.orderService.orderPrice.subscribe(value => {
      this.orderPrice = value;
    });
  }
  constructor(private orderService: OrderService) {
  }
}
