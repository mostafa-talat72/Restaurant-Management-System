import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ProductStatus } from 'src/model/product-status';

@Injectable({
  providedIn: 'root'
})
export class ProductStatusService {
  private baseUrl: string = 'http://localhost:8085/product-status';


  constructor(private http: HttpClient) { }

  getAllProductStatuses():Observable<ProductStatus[]>{
    return this.http.get<ProductStatus[]>(this.baseUrl).pipe(
      response => response
    );
  }

}
