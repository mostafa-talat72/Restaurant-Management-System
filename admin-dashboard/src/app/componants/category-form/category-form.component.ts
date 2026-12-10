import { Component } from '@angular/core';

/**
 * UI-only add/edit category form.
 * The same component serves /categories/new and /categories/:id/edit.
 * Read the route parameter, load the category, and submit the payload here.
 */
@Component({
  selector: 'app-category-form',
  templateUrl: './category-form.component.html',
  styleUrls: ['./category-form.component.css']
})
export class CategoryFormComponent {
}
