import { Component } from '@angular/core';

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
export class ProductFormComponent {
}
