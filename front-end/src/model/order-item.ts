import {Product} from "./product";

export class OrderItem {
  id: number;

  product: Product;

  quantity: number;

  constructor(product: Product) {
    this.product = product;
    this.quantity = 1;
  }
}
