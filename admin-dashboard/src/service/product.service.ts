import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Page } from 'src/model/page';
import { Product } from 'src/model/product';
import { ProductForm } from 'src/model/product-form';
import { ProductRequest } from 'src/model/product-request';
import { ProductUpdate } from 'src/model/product-update';

@Injectable({
  providedIn: 'root'
})
export class ProductService {

  private baseUrl: string = 'http://localhost:8085/products';


  constructor(private http: HttpClient) { }

  getAllProducts(page, size): Observable<Page<Product>> {
    return this.http.get<Page<Product>>(this.baseUrl, {params: {page, size}}).pipe(
      response => response
    );
  }

  getProductFormById(id: number): Observable<ProductForm>{
    return this.http.get<ProductForm>(`${this.baseUrl}/update/${id}`).pipe(
      response => response
    );
  }

  getProductsByCategoryId(categoryId: number, page, size):Observable<Page<Product>> {
    return this.http.get<Page<Product>>(`${this.baseUrl}/category/${categoryId}`, {params: {page, size}}).pipe(
      response => response
    );
  }

  search(key: string, page, size): Observable<Page<Product>>{
    return this.http.get<Page<Product>>(`${this.baseUrl}/search`, {params: {key, page, size}}).pipe(
      response => response
    );
  }

  saveProduct(request: ProductRequest):Observable<ProductForm>{
    return this.http.post<ProductForm>(this.baseUrl, request).pipe(
      response => response
    );
  }

  updateProduct(request: ProductUpdate):Observable<ProductForm>{
    return this.http.put<ProductForm>(this.baseUrl, request).pipe(
      response => response
    );
  }

  deleteProduct(id):Observable<any>{
    return this.http.delete<any>(this.baseUrl, {params: {id}}).pipe(
      response => response
    );
  }
}
