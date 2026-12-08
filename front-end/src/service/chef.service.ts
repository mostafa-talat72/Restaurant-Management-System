import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Chef} from "../model/chef";
import {Observable} from "rxjs";
import {map} from "rxjs/internal/operators";

@Injectable({
  providedIn: 'root'
})
export class ChefService{

  private apiUrl: string = 'http://localhost:8085/chefs';

  constructor(private http: HttpClient) { }

  getAllChefs(): Observable<Chef[]>{
    return this.http.get<Chef[]>(this.apiUrl).pipe(
      map(
        response => response
      )
    );
  }
}
