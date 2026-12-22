export interface ProductRequest {

  name: { [key: string]: string };

  image?: string;

  description?: { [key: string]: string };

  price: number;

  categoryId: number;

  statusId?: number;
}
