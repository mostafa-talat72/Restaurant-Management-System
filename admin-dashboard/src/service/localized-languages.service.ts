import { Injectable } from '@angular/core';
import { SupportedLanguage } from 'src/model/supported-language';

@Injectable({
  providedIn: 'root'
})
export class LocalizedLanguagesService {

  private readonly SUPPORTED_LANGUAGES: SupportedLanguage[] =[
    { key: 'en', label: 'English' },
    { key: 'ar', label: 'العربية' },
  ]
  constructor() { }


  getSupportedLanguage(): SupportedLanguage[]{
    return this.SUPPORTED_LANGUAGES;
  }

}
