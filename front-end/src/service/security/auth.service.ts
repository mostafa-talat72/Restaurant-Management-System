import { Injectable } from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {map} from "rxjs/internal/operators";
import {TranslateService} from "@ngx-translate/core";

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private baseUrl: string = 'http://localhost:8085/auth';
  constructor(private http: HttpClient) { }

  signUp(username: string, password: string): Observable<any>{
    return this.http.post<any>(this.baseUrl + '/signup'
      ,{ username, password})
      .pipe(
        map (
          response => response
        )
      );
  }

  login(username: string, password: string): Observable<any>{
    return this.http.post<any>(this.baseUrl + '/login'
      ,{ username, password})
      .pipe(
        map (
          response => response
        )
      );
  }

  isUserLogin(): boolean{
    return sessionStorage.getItem("token") !== null
      && sessionStorage.getItem("token") !== undefined
      && sessionStorage.getItem("token") !== '';
  }

  logout() : void {
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('username');
    sessionStorage.removeItem('roles');
  }
}
