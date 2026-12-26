import { Injectable } from '@angular/core';
import { TranslateService } from '@ngx-translate/core';
import { Observable } from 'rxjs';

export type AppLang = 'en' | 'ar';

@Injectable({
  providedIn: 'root'
})
export class LanguageService {

  readonly languages: AppLang[] = ['en', 'ar'];
  private readonly storageKey = 'lang';

  constructor(private translate: TranslateService) {
    this.translate.addLangs(this.languages);
    this.translate.setDefaultLang('en');
    this.translate.onLangChange.subscribe(() => this.applyToDocument());
  }

  get current(): AppLang {
    return this.translate.currentLang === 'ar' ? 'ar' : 'en';
  }

  // Called by APP_INITIALIZER so the app renders only after the saved language is loaded
  init(): Observable<unknown> {
    return this.translate.use(this.storedLang());
  }

  use(lang: AppLang): void {
    localStorage.setItem(this.storageKey, lang);
    this.translate.use(lang);
  }

  private storedLang(): AppLang {
    const saved = localStorage.getItem(this.storageKey) as AppLang;
    return this.languages.indexOf(saved) > -1 ? saved : 'en';
  }

  // Keeps <html dir/lang>, the Arabic font class and the page title in sync with the language
  private applyToDocument(): void {
    const lang = this.current;
    document.documentElement.lang = lang;
    document.documentElement.dir = lang === 'ar' ? 'rtl' : 'ltr';
    document.body.classList.toggle('lang-ar', lang === 'ar');
    document.title = this.translate.instant('app.title');
  }
}
