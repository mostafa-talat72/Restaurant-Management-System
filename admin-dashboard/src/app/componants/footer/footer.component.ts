import {Component} from '@angular/core';
import { AuthService } from 'src/service/auth.service';

// UI-only footer: static markup and translations, no auth state.
@Component({
  selector: 'app-footer',
  templateUrl: './footer.component.html',
  styleUrls: ['./footer.component.css']
})
export class FooterComponent {

  constructor(private authService: AuthService) {
  }

  isUserLogin(): boolean {
    return this.authService.isUserLoggedIn();
  }
}
