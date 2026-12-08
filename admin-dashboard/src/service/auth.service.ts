import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs/internal/Observable';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private baseUrl: string = 'http://localhost:8085/auth';

  constructor(private http: HttpClient,) { }

  login(username: string, password: string):Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/login-staff`, { username, password })
    .pipe(
      response => response
    );
  }

  isUserLoggedIn(): boolean {
    return sessionStorage.getItem('token') !== null
      && sessionStorage.getItem('token') !== undefined
      && sessionStorage.getItem('token') !== '';
  }

  logout(): void {
    sessionStorage.removeItem('username');
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('roles');
  }
}
