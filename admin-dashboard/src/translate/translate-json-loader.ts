import {HttpClient} from '@angular/common/http';
import {TranslateLoader} from '@ngx-translate/core';
import {Observable} from 'rxjs';

// Translation-only file: loads the JSON dictionaries from assets/i18n.
// It contains no application/business logic.
export class TranslateJsonLoader implements TranslateLoader {

  constructor(private http: HttpClient) {
  }

  getTranslation(lang: string): Observable<unknown> {
    return this.http.get(`./assets/i18n/${lang}.json`);
  }
}
