import {OrderStatus} from "./order-status";
import {OrderItem} from "./order-item";

export class Order {
  id: number;

  user: string;

  orderRef: string;

  orderStatus: OrderStatus;

  totalQuantity: number;

  totalPrice: number;

  processInstanceKey: number;

  createdAt: Date

  createdBy: string;

  updatedAt: Date;

  updatedBy: string;

  items: OrderItem[] = [];


}
