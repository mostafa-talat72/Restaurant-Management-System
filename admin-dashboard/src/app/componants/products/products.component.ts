import { Category } from 'src/model/category';
import { CategoryService } from './../../../service/category.service';
import { Component, OnInit } from '@angular/core';
import { Page } from 'src/model/page';
import { Product } from 'src/model/product';
import { ProductService } from 'src/service/product.service';
import { error } from '@angular/compiler/src/util';
import { TranslateService } from '@ngx-translate/core';

/**
 * UI-only products list.
 * The table, filters, and pagination are static demo data.
 * Wire this component to the products API and pagination next.
 */
@Component({
  selector: 'app-products',
  templateUrl: './products.component.html',
  styleUrls: ['./products.component.css']
})
export class ProductsComponent implements OnInit {

  products: Product[] = [];
  categories: Category[] = [];
  page: number = 1;
  pageSize: number = 10;
  totalPages: number = 1;
  totalElements: number = 0;
  selectedCategoryId = null;
  pendingDeleteProductId: number | null = null;
  readonly pageSizes: number[] = [2, 5, 10, 20, 50];
  errorMessage: string = '';
  ngOnInit(): void {
    this.getByAction();
  }

  constructor(private productService: ProductService,
    private categoryService : CategoryService,
    private translate : TranslateService) {
      this.translate.onLangChange.subscribe(
        () =>{
          this.getAllCategories();
          this.getAllProducts();
        }
      )
    }


  getByAction(){
    this.getAllProducts();
    this.getAllCategories();
  }

  getAllProducts(){
    this.productService.getAllProducts(this.page, this.pageSize).subscribe(
      successResponse => {
        this.setPage(successResponse);
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message;
      }
    );
  }

  onPageSizeChange(newPageSize: number): void {
    this.pageSize = newPageSize;
    this.page = 1;
    this.onCategoryChange();
  }

  onPageChange(newPage: number): void {
    this.page = newPage;
    this.onCategoryChange();
  }

  setPage(page: Page<Product>){
      this.products = page.content;
      this.totalElements = page.totalElements;
      this.totalPages = page.totalPages;
  }

  getAllCategories(){
    this.categoryService.getAllCategories().subscribe(
      successResponse => {
        this.categories = successResponse;
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message;
      }
    );
  }


  onCategoryChange(){
    if(this.selectedCategoryId == null){
      this.getAllProducts();
    }else{
      this.getProductsByCategoryId(this.selectedCategoryId);
    }
  }

  getProductsByCategoryId(categoryId: number){
    this.productService.getProductsByCategoryId(categoryId, this.page, this.pageSize).subscribe(
      successResponse => {
        this.setPage(successResponse);
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message;
      }
    );
  }

  search(key: string){
    this.productService.search(key, this.page, this.pageSize).subscribe(
      successResponse => {
        this.selectedCategoryId = null;
        this.setPage(successResponse);
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message;
      }
    );
  }

  deleteProduct(){
    this.productService.deleteProduct(this.pendingDeleteProductId).subscribe(
      successResponse => {
        console.log(JSON.stringify(successResponse));
        this.onCategoryChange();
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message;
      }
    );
  }
}
