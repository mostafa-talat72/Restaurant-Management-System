import { Component } from '@angular/core';

/**
 * UI-only add/edit user form.
 * The same component serves /users/new and /users/:id/edit.
 * Read the route parameter, load the user, and submit the payload here.
 */
@Component({
  selector: 'app-user-form',
  templateUrl: './user-form.component.html',
  styleUrls: ['./user-form.component.css']
})
export class UserFormComponent {
}
