import { error } from '@angular/compiler/src/util';
import { ProductStatusService } from './../../../service/product-status.service';
import { ProductUpdate } from './../../../model/product-update';
import { SupportedLanguage } from './../../../model/supported-language';
import { LocalizedLanguagesService } from './../../../service/localized-languages.service';
import { Category } from './../../../model/category';
import { CategoryService } from './../../../service/category.service';
import { ProductService } from 'src/service/product.service';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ProductForm } from 'src/model/product-form';
import { ProductRequest } from 'src/model/product-request';
import { ProductStatus } from 'src/model/product-status';
import { TranslateService } from '@ngx-translate/core';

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
  statuses: ProductStatus[] = [];
  supportedLanguages: SupportedLanguage[] = [];
  nameSelectedLanguage = new Set<string>();
  descriptionSelectedLanguage = new Set<string>();
  nameActiveLang = 'en';
  descriptionActiveLang = 'en';
  selectedCategoryId: number;
  selectedStatusId: number;
  isNewProduct: boolean = true;
  loading: boolean = false;
  errorMessage: string = '';
  fieldErrors: { [key: string]: string } = {};

  ngOnInit(): void {
    this.getSupportedLanguage();
    this.getAllCategories();
    this.getAllProductStatuses();
    const isIdExists : boolean = this.activatedRoute.snapshot.paramMap.has("id");

    if(isIdExists){
      const id = this.activatedRoute.snapshot.paramMap.get("id");
      if (id !== null) {
        this.getProductFormById(Number(id));
        this.isNewProduct = false;
      }
    } else {
      // New product: both supported languages start selected.
      this.initSelectedLanguages(this.product);
      this.isNewProduct = true;
    }
  }

  constructor(private productService : ProductService,
      private activatedRoute : ActivatedRoute,
      private router : Router,
      private categoryService : CategoryService,private productStatusService : ProductStatusService,
      private localizedLanguagesService :LocalizedLanguagesService,
      private translate: TranslateService){
        this.translate.onLangChange.subscribe( () => {
            this.getAllCategories();
            this.getAllProductStatuses();
          }
        );
  }

  getProductFormById(id: number){
    this.productService.getProductFormById(id).subscribe(
      successResponse => {
        this.product = successResponse;
        if (!this.product.name) this.product.name = {};
        if (!this.product.description) this.product.description = {};
        this.selectedCategoryId = this.product.category?.id;
        this.selectedStatusId = this.product.status?.id;
        this.initSelectedLanguages(this.product);
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message ?? '';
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

  getAllProductStatuses(){
    this.productStatusService.getAllProductStatuses().subscribe(
      successResponse => {
        this.statuses = successResponse;
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message ?? '';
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

  onSave(){
    if(this.isNewProduct == true){
      this.saveProduct();
    }else{
      this.updateProduct()
    }
  }

  saveProduct(){
    this.loading = true;
    const request: ProductRequest = {
      name: this.product.name,

      image: this.product.image,

      description: this.product.description,

      price: this.product.price,

      categoryId: this.selectedCategoryId,

      statusId: this.selectedStatusId
    }

    this.productService.saveProduct(request).subscribe(
      successResponse => {
        this.product = successResponse;
        this.router.navigate(['/products', this.product.id, 'edit']);
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message ?? '';
        this.fieldErrors = errorResponse?.error?.errors;
        this.loading = false;
      }
    )
  }

  updateProduct(){
    this.loading = true;
    const request: ProductUpdate = {
      id: this.product.id,

      name: this.product.name,

      image: this.product.image,

      description: this.product.description,

      price: this.product.price,

      categoryId: this.selectedCategoryId,

      statusId: this.selectedStatusId
    }

    this.productService.updateProduct(request).subscribe(
      successResponse => {
        this.product = successResponse;
        this.router.navigate(['/products'])
      },
      errorResponse => {
        this.errorMessage = errorResponse?.error?.message ?? '';
        this.fieldErrors = errorResponse?.error?.errors;
        this.loading = false;
      }
    )
  }
}
