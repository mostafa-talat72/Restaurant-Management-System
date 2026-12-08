import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {Category} from "../model/category";
import {map} from "rxjs/internal/operators";

@Injectable({
  providedIn: 'root'
})
export class CategoryService {
  private apiUrl: string = 'http://localhost:8085/categories';

  constructor(private http: HttpClient) { }

  getAllCategories(): Observable<Category[]>{
    return this.http.get<Category[]>(this.apiUrl).pipe(
      map(
        response => response
      )
    );
  }
}
