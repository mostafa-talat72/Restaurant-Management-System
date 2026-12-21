import { OrderItem } from "./order-item";
import { OrderStatus } from "./order-status";

export class Order {
  id: number;

  user: string;

  orderRef: string;

  orderStatus: OrderStatus;

  totalQuantity: number;

  totalPrice: number;

  processInstanceKey: number;

  createdAt: Date;

  createdBy: string;

  updatedAt: Date;

  updatedBy: string;

  items: OrderItem[];
}
