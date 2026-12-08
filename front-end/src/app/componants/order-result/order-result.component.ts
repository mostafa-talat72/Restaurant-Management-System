import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Order } from 'src/model/order';
import { StyleService } from 'src/service/style.service';

// Design-only component: static markup + styles, no logic.
// Add your data/state here when you wire it up.
@Component({
  selector: 'app-order-result',
  templateUrl: './order-result.component.html',
  styleUrls: ['./order-result.component.css']
})
export class OrderResultComponent implements OnInit {

  success: boolean | null = null;
  order: Order | null = null;
  errorMessage: string | null = null;

  ngOnInit(): void {
      const state = history.state;
      this.success = state.success;
      if (this.success) {
          this.order = state.order;
      } else if(!this.success && state.error) {
          this.errorMessage = state.error;
      }else{
        this.router.navigate(['/products']);
      }

  }

  constructor(private router: Router, private styleService: StyleService) { }

  getStatusStyle(statusCode: string | ''): string {
    return this.styleService.getStatusStyle(statusCode);
  }
}
