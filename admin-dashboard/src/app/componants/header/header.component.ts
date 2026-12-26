import { AuthService } from 'src/service/auth.service';
import {Component} from '@angular/core';
import {TranslateService} from '@ngx-translate/core';
import {AppLang, LanguageService} from '../../../service/language.service';
import { Router } from '@angular/router';

// UI-only header: language switching is real, everything else is static markup.
@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent {

  constructor( private authService: AuthService, public translate: TranslateService ,
              private languageService: LanguageService,
              private router: Router
  ) {
  }

  get currentLang(): AppLang {
    return this.languageService.current;
  }

  setLang(lang: AppLang): void {
    this.languageService.use(lang);
  }

  isUserLoggedIn(): boolean {
    return this.authService.isUserLoggedIn();
  }

  logout(): void {
    this.authService.logout();
    this.router.navigateByUrl('/login');
  }
}
