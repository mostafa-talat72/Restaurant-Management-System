import { Category } from "./category";
import { ProductStatus } from "./product-status";

export class ProductForm {

  id: number;

  name: { [key: string]: string };

  image: string;

  description: { [key: string]: string };

  price: number;

  category: Category;

  status: ProductStatus;
}
