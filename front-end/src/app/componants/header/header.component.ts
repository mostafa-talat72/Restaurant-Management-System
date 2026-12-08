import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AppLang, LanguageService } from '../../../service/language.service';
import { CategoryService } from '../../../service/category.service';
import { Category } from '../../../model/category';
import {AuthService} from "../../../service/security/auth.service";

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent implements OnInit {

  categories: Category[] = [];

  constructor(private router: Router,
              public language: LanguageService,
              private categoryService: CategoryService,
              private authService: AuthService) {
  }

  ngOnInit(): void {
    this.categoryService.getAllCategories().subscribe(
      response => this.categories = response
    );
  }

  handelSearch(key: string): void {
    const query = (key || '').trim();
    if (!query) {
      return;
    }
    this.router.navigateByUrl('/search/' + encodeURIComponent(query));
  }

  setLang(lang: AppLang): void {
    this.language.use(lang);
  }


  logout(): void {
    this.authService.logout();
    this.router.navigateByUrl('/login');
  }

  isUserLogin(): boolean {
    return this.authService.isUserLogin();
  }
}
