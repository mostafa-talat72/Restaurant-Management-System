import {Component, OnInit} from '@angular/core';
import {ProductService} from "../../../service/product.service";
import {Product} from "../../../model/product";
import {Page} from "../../../model/page";
import {ActivatedRoute} from "@angular/router";
import {OrderService} from "../../../service/order.service";
import {OrderItem} from "../../../model/order-item";

@Component({
  selector: 'app-products',
  templateUrl: './products.component.html',
  styleUrls: ['./products.component.css']
})
export class ProductsComponent implements OnInit {
  products: Product[] = [];
  page: number = 1;
  pageSize: number = 10;
  totalPages: number = 1;
  totalElements: number = 0;
  readonly pageSizes: number[] = [2, 5, 10, 20, 50];
  constructor(private productService: ProductService,
              private activatedRoute: ActivatedRoute,
              private orderService: OrderService) {
  }

  ngOnInit(): void {
    this.activatedRoute.paramMap.subscribe(() => {
      this.page = 1;
      this.getProductsBasedOnAction();
    });
  }

  getProductsBasedOnAction(): void {

    let isIdExist = this.activatedRoute.snapshot.paramMap.has("id");
    let isKeyExist = this.activatedRoute.snapshot.paramMap.has("key");

    if(isIdExist){
      this.getProductsByCategoryId(this.activatedRoute.snapshot.paramMap.get("id"));
    }else if(isKeyExist){
      this.search(this.activatedRoute.snapshot.paramMap.get("key"));
    }else{
      this.getProducts();
    }
  }

  getProducts(): void {
    this.productService.getAllProducts(this.page, this.pageSize).subscribe(
      response => this.setPage(response)
    );
  }

  getProductsByCategoryId(id): void {
    this.productService.getProductsByCategoryId(id,this.page, this.pageSize).subscribe(
      response => this.setPage(response)
    );
  }

  search(key): void {
    this.productService.search(key,this.page, this.pageSize).subscribe(
      response => this.setPage(response)
    );
  }

  private setPage(response: Page<Product>): void {
    this.products = response.content;
    this.totalPages = response.totalPages || 1;
    this.totalElements = response.totalElements;
    this.page = response.number + 1;
  }

  onPageChange(page: number): void {
    if (page === this.page) return;
    this.page = page;
    this.getProductsBasedOnAction();
  }

  onPageSizeChange(size): void {
    this.pageSize = +size;
    this.page = 1;
    this.getProductsBasedOnAction();
  }

  addOrderItem(product: Product){
    let orderItem = new OrderItem(product);
    this.orderService.addOrderItem(orderItem);
  }
}
