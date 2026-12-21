import { SupportedLanguage } from './../../../model/supported-language';
import { LocalizedLanguagesService } from './../../../service/localized-languages.service';
import { Category } from './../../../model/category';
import { CategoryService } from './../../../service/category.service';
import { ProductService } from 'src/service/product.service';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { ProductForm } from 'src/model/product-form';

/**
 * UI-only add/edit product form.
 * The same component serves /products/new and /products/:id/edit.
 * Read the route parameter, load the product, and submit the payload here.
 */
@Component({
  selector: 'app-product-form',
  templateUrl: './product-form.component.html',
  styleUrls: ['./product-form.component.css']
})
export class ProductFormComponent implements OnInit{

  product: ProductForm = { name: {}, description: {} } as ProductForm;
  categories: Category[] = [];
  supportedLanguages: SupportedLanguage[] = [];
  nameSelectedLanguage = new Set<string>();
  descriptionSelectedLanguage = new Set<string>();
  nameActiveLang = 'en';
  descriptionActiveLang = 'en';
  selectedCategoryId: number;

  ngOnInit(): void {
    this.getSupportedLanguage();
    this.getAllCategories();

    const isIdExists : boolean = this.activatedRoute.snapshot.paramMap.has("id");

    if(isIdExists){
      this.getProductFormById(this.activatedRoute.snapshot.paramMap.get("id"));
    } else {
      // New product: both supported languages start selected.
      this.initSelectedLanguages(this.product);
    }
  }

  constructor(private productService : ProductService,
      private activatedRoute : ActivatedRoute,
      private categoryService : CategoryService, private localizedLanguagesService :LocalizedLanguagesService){
  }

  getProductFormById(id){
    this.productService.getProductFormById(id).subscribe(
      successResponse => {
        this.product = successResponse;
        if (!this.product.name) this.product.name = {};
        if (!this.product.description) this.product.description = {};
        this.selectedCategoryId = this.product.category?.id;
        this.initSelectedLanguages(this.product);
      },
      errorResponse => {
        console.log(JSON.stringify(errorResponse));
      }
    );
  }

  getAllCategories(){
    this.categoryService.getAllCategories().subscribe(
      successResponse => {
        this.categories = successResponse;
      },
      errorResponse => {
        console.log(JSON.stringify(errorResponse));
      }
    );
  }

  getSupportedLanguage(){
    this.supportedLanguages = this.localizedLanguagesService.getSupportedLanguage();
  }

  // Builds the selected-language sets from a product's stored translations.
  // Loaded data wins per field; an empty/absent field defaults to all
  // supported languages (the new-product case).
  private initSelectedLanguages(product: ProductForm){
    const nameKeys = Object.keys(product.name ?? {});
    const descriptionKeys = Object.keys(product.description ?? {});
    const allKeys = this.supportedLanguages.map(language => language.key);

    this.nameSelectedLanguage = new Set(nameKeys.length ? nameKeys : allKeys);
    this.descriptionSelectedLanguage = new Set(descriptionKeys.length ? descriptionKeys : allKeys);

    this.nameActiveLang = this.nameSelectedLanguage.values().next().value ?? 'en';
    this.descriptionActiveLang = this.descriptionSelectedLanguage.values().next().value ?? 'en';
  }

  isSelected(selectedLanguages: Set<string>, key: string):boolean{
    return selectedLanguages.has(key);
  }

  selectLanguage(selectedLanguages: Set<string>, key: string){
    selectedLanguages.add(key);
  }

  deselectLanguage(selectedLanguages: Set<string>, key: string){
    selectedLanguages.delete(key);
  }

}
