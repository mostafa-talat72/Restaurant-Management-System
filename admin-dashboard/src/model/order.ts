import { OrderItem } from "./order-item";
import { OrderStatus } from "./order-status";

export class Order {
  id: number;

  user: string;

  orderRef: string;

  orderStatus: OrderStatus;

  totalQuantity: number;

  totalPrice: number;

  processInstanceKey: string;

  createdAt: Date;

  updatedAt: Date;

  items: OrderItem[];
}
