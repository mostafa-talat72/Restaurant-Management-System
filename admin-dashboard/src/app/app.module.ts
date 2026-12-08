import {RouterModule, Routes} from '@angular/router';
import {AppComponent} from './app.component';
import {APP_INITIALIZER, NgModule} from '@angular/core';
import {BrowserModule} from '@angular/platform-browser';
import {HTTP_INTERCEPTORS, HttpClient, HttpClientModule} from '@angular/common/http';
import {TranslateLoader, TranslateModule, TranslateService} from '@ngx-translate/core';
import {HeaderComponent} from './componants/header/header.component';
import {FooterComponent} from './componants/footer/footer.component';
import {LoginComponent} from './componants/login/login.component';
import {PendingOrdersComponent} from './componants/pending-orders/pending-orders.component';
import {TranslateJsonLoader} from '../translate/translate-json-loader';
import {APP_LANGS, applyLanguage, storedLang} from '../translate/language';
import { AuthGuard } from 'src/gaurd/auth.guard';
import { LoginGuard } from 'src/gaurd/login.guard';
import { AuthInterceptor } from 'src/interceptor/auth.interceptor';

export function translateLoaderFactory(http: HttpClient): TranslateLoader {
  return new TranslateJsonLoader(http);
}

export function languageInitFactory(translate: TranslateService): () => Promise<unknown> {
  return () => {
    translate.addLangs(APP_LANGS);
    translate.setDefaultLang('en');
    return applyLanguage(translate, storedLang()).catch(() => undefined);
  };
}

// UI-only routes: no guards, no auth, no API wiring.
export const routes: Routes = [
  {path: 'pending-orders', component: PendingOrdersComponent, canActivate: [AuthGuard]},
  {path: 'login', component: LoginComponent, canActivate: [LoginGuard]},
  {path: '', redirectTo: '/pending-orders', pathMatch: 'full'},
  {path: '**', redirectTo: '/pending-orders', pathMatch: 'full'}
];

@NgModule({
  declarations: [
    AppComponent,
    HeaderComponent,
    FooterComponent,
    LoginComponent,
    PendingOrdersComponent
  ],
  imports: [
    RouterModule.forRoot(routes),
    BrowserModule,
    HttpClientModule,
    TranslateModule.forRoot({
      defaultLanguage: 'en',
      loader: {
        provide: TranslateLoader,
        useFactory: translateLoaderFactory,
        deps: [HttpClient]
      }
    })
  ],
  providers: [
    {
      provide: APP_INITIALIZER,
      useFactory: languageInitFactory,
      deps: [TranslateService],
      multi: true
    },
    {
      provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true
    }
  ],
  bootstrap: [
    AppComponent
  ]
})
export class AppModule {
}
