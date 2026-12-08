import {Component} from '@angular/core';
import { Router } from '@angular/router';
import { TranslateService } from '@ngx-translate/core';
import { AuthService } from 'src/service/auth.service';

// UI-only login form.
// Hook your auth service and validation inside onSubmit() when you wire it.
@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {

  showPassword = false;
  loading = false;

  usernameError = '';
  passwordError = '';
  messageError = '';

  constructor(private translate: TranslateService,
    private authService: AuthService, private router: Router) {}

  login(username: string, password: string): void {
    this.loading = true;
    this.authService.login(username, password).subscribe(
      successResponse => {
        sessionStorage.setItem('username', successResponse.username);
        sessionStorage.setItem('token', successResponse.token);
        sessionStorage.setItem('roles', successResponse.roles);
        this.router.navigate(['/pending-orders']);
      },
      errorResponse => {
        const body = errorResponse.error ?? {};
        const errors : Record<string, string> = body.errors ?? {};
        Object.entries(errors).forEach(([filed, message]) => {
          if(filed === 'username') {
            this.usernameError = message;
          }
          if(filed === 'password') {
            this.passwordError = message;
          }
        });

        this.loading = false;

        if(body.message){
          this.messageError = body.message
        }
      }
    );

    setTimeout(() => {
      this.clearErrors();
    }, 5000);
  }

  clearErrors(): void {
    this.usernameError = '';
    this.passwordError = '';
    this.messageError = '';
  }


  isValidate(username: string | null | undefined, password: string | null | undefined): boolean {
    const user = (username ?? '').trim();
    const pass = password ?? '';

    this.usernameError = user
      ? ''
      : this.translate.instant('auth.login.errors.usernameRequired');

    this.passwordError = pass.trim()
      ? ''
      : this.translate.instant('auth.login.errors.passwordRequired');

    return user.length > 0 && pass.trim().length > 0;
  }
}
