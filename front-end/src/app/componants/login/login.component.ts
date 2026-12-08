import {Component, OnInit} from '@angular/core';
import {TranslateService} from "@ngx-translate/core";
import {AuthService} from "../../../service/security/auth.service";
import {Router} from "@angular/router";

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit{

  showPassword = false;

  usernameError = "";
  passwordError = "";
  confirmPasswordError = "";
  messageError = "";

  constructor(private translate: TranslateService, private authService: AuthService
    ,private router: Router) {
  }

  ngOnInit(): void {
  }

  onSubmit(username: string | null | undefined, password: string | null | undefined): void {

    if(this.isValidate(username, password)){
      this.authService.login(username, password).subscribe(
        next =>{
          sessionStorage.setItem("username", next.username);
          sessionStorage.setItem("token", next.token);
          sessionStorage.setItem("roles", next.roles);

          this.router.navigateByUrl("/products");
        },
        error => {
          const body = error.error ?? {};
          const errors: Record<string, string> = body.errors ?? {};

          Object.entries(errors).forEach(([field, message]) => {
            if(field === "username") {
              this.usernameError = message;
            }
            if(field === "password") {
              this.passwordError = message;
            }
          });

          if (!body.errors) {
            this.messageError = body.message;
          }

        }
      )
    }

    setTimeout( () => {
        this.usernameError = "";
        this.passwordError = "";
        this.confirmPasswordError = "";
        this.messageError = "";
      }, 3000
    )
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

