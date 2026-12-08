import { Component, OnInit } from '@angular/core';
import {AuthService} from "../../../service/security/auth.service";

@Component({
  selector: 'app-footer',
  templateUrl: './footer.component.html',
  styleUrls: ['./footer.component.css']
})
export class FooterComponent implements OnInit {

  constructor(private authService: AuthService) { }

  ngOnInit(): void {
  }

  isUserLoggedIn():boolean {
    return this.authService.isUserLogin();
  }
}
