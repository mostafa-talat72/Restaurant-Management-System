import { Category } from "./category";
import { ProductStatus } from "./product-status";

export class Product {
  id: number;

  name: string;

  image: string;

  description: string;

  price: number;

  category: Category;

  status: ProductStatus;
}
