import { AuthService } from 'src/service/auth.service';
import {Component} from '@angular/core';
import {TranslateService} from '@ngx-translate/core';
import {AppLang, applyLanguage} from '../../../translate/language';
import { Router } from '@angular/router';

// UI-only header: language switching is real, everything else is static markup.
@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent {

  constructor( private authService: AuthService, public translate: TranslateService ,
              private router: Router
  ) {
  }

  get currentLang(): AppLang {
    return this.translate.currentLang === 'ar' ? 'ar' : 'en';
  }

  setLang(lang: AppLang): void {
    applyLanguage(this.translate, lang);
  }

  isUserLoggedIn(): boolean {
    return this.authService.isUserLoggedIn();
  }

  logout(): void {
    this.authService.logout();
    this.router.navigateByUrl('/login');
  }
}
