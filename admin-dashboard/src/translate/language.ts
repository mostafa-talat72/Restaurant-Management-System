import {TranslateService} from '@ngx-translate/core';

// Translation helpers only (no service, no API calls).
export type AppLang = 'en' | 'ar';

export const APP_LANGS: AppLang[] = ['en', 'ar'];

const STORAGE_KEY = 'lang';

export function storedLang(): AppLang {
  return localStorage.getItem(STORAGE_KEY) === 'ar' ? 'ar' : 'en';
}

// Switches the UI language and keeps <html dir/lang> and the page title in sync.
export function applyLanguage(translate: TranslateService, lang: AppLang): Promise<unknown> {
  localStorage.setItem(STORAGE_KEY, lang);

  return translate.use(lang).toPromise().then(() => {
    document.documentElement.lang = lang;
    document.documentElement.dir = lang === 'ar' ? 'rtl' : 'ltr';
    document.title = translate.instant('app.title');
  });
}
