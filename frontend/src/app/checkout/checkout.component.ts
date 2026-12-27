import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Cart } from '../models/cart';
import { CartService } from '../services/cart.service';
import { OrderService } from '../services/order.service';

@Component({
  selector: 'app-checkout',
  templateUrl: './checkout.component.html',
  styleUrls: []
})
export class CheckoutComponent implements OnInit {
  cart: Cart | null = null;
  loading = true;
  submitting = false;
  errorMessage = '';

  constructor(private readonly cartService: CartService, private readonly orderService: OrderService, private readonly router: Router) {}

  ngOnInit(): void {
    this.cartService.getCart().subscribe({
      next: cart => { this.cart = cart; this.loading = false; },
      error: () => { this.errorMessage = 'Your bag could not load. Please return to your bag and try again.'; this.loading = false; }
    });
  }

  placeOrder(): void {
    if (!this.cart?.items.length || this.submitting) return;
    this.submitting = true;
    this.errorMessage = '';
    this.orderService.placeOrder({ cartId: this.cart.cartId }).subscribe({
      next: order => {
        this.cartService.resetCart();
        this.router.navigate(['/order-confirmation', order.id]);
      },
      error: error => {
        this.errorMessage = error?.error?.message || 'We could not place this demo order. Please try again.';
        this.submitting = false;
      }
    });
  }
}
