import {Component, OnInit} from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import {AuthService} from "../../../service/security/auth.service";
import {HttpErrorResponse} from "@angular/common/http";
import {Router} from "@angular/router";

@Component({
  selector: 'app-signup',
  templateUrl: './signup.component.html',
  styleUrls: ['./signup.component.css']
})
export class SignupComponent implements OnInit{

  USERNAME_PATTERN = /^[A-Za-z0-9._-]{3,100}$/;
  showPassword = false;
  showConfirmPassword = false;

  usernameError = "";
  passwordError = "";
  confirmPasswordError = "";
  messageError = "";

  constructor(private translate: TranslateService, private authService: AuthService
              ,private router: Router) {
  }

  ngOnInit(): void {
  }

  onSubmit(username, password, confirmPassword): void {

    if(this.isValidate(username, password, confirmPassword)){
      this.authService.signUp(username, password).subscribe(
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


  isValidate(username, password, confirmPassword): boolean{
    return this.checkEmpty(username, password, confirmPassword) && this.validateUsername(username)
          && this.validatePassword(password) && this.passwordMissmatch(password, confirmPassword);
  }


  checkEmpty(username, password, confirmPassword): boolean{
    if(!username){
      this.usernameError = this.translate.instant('auth.signup.errors.usernameRequired');
    }
    if(!password){
      this.passwordError = this.translate.instant('auth.signup.errors.passwordRequired');
    }
    if(!confirmPassword){
      this.confirmPasswordError = this.translate.instant('auth.signup.errors.confirmRequired');
    }
    return username && password && confirmPassword;
  }

  validateUsername(username): boolean{
    if(username.size < 3)
      this.usernameError = this.translate.instant('auth.signup.errors.usernameMin');
    else if(username.size > 20)
      this.usernameError = this.translate.instant('auth.signup.errors.usernameMax');
    else if(!this.USERNAME_PATTERN.test(username)){
      this.usernameError = this.translate.instant('auth.signup.errors.usernamePattern');
    }
    return !this.usernameError;
  }

  validatePassword(password): boolean{
    if(password.size < 8){
      this.passwordError = this.translate.instant('auth.signup.errors.passwordMin');
    }

    return !this.passwordError;
  }

  passwordMissmatch(password, confirmPassword): boolean {
    this.messageError = "";
    if(password != confirmPassword){
      this.messageError = this.translate.instant('auth.signup.errors.mismatch');
    }

    return !this.messageError;
  }


}
