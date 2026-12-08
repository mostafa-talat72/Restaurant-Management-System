import { Injectable } from '@angular/core';
import {HttpClient, HttpParams} from "@angular/common/http";
import {Observable} from "rxjs";
import {Product} from "../model/product";
import {Page} from "../model/page";

@Injectable({
  providedIn: 'root'
})
export class ProductService {

  private apiUrl: string = 'http://localhost:8085/products';

  constructor(private http:HttpClient) { }

  getAllProducts(page: number, size: number): Observable<Page<Product>>{
    return this.http.get<Page<Product>>(this.apiUrl, {params: this.pageParams(page, size)});
  }

  getProductsByCategoryId(id: string, page: number, size: number): Observable<Page<Product>>{
    return this.http.get<Page<Product>>(this.apiUrl + '/category/' + id, {params: this.pageParams(page, size)});
  }

  search(key: string, page: number, size: number): Observable<Page<Product>>{
    const params = this.pageParams(page, size).set('key', key);
    return this.http.get<Page<Product>>(this.apiUrl + '/search', {params});
  }

  private pageParams(page: number, size: number): HttpParams {
    return new HttpParams().set('page', page.toString()).set('size', size.toString());
  }
}
