import { Component, OnInit } from '@angular/core';
import { Cart } from '../models/cart';
import { CartService } from '../services/cart.service';

@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: []
})
export class CartComponent implements OnInit {
  cart: Cart | null = null;
  errorMessage = '';
  loading = true;

  constructor(private readonly cartService: CartService) {}

  ngOnInit(): void { this.refresh(); }

  refresh(): void {
    this.loading = true;
    this.cartService.getCart().subscribe({
      next: cart => { this.cart = cart; this.loading = false; },
      error: () => { this.errorMessage = 'Your bag could not load. Please try again.'; this.loading = false; }
    });
  }

  setQuantity(productId: number, quantity: number): void {
    if (quantity < 1) { this.remove(productId); return; }
    this.cartService.updateQuantity(productId, quantity).subscribe({
      next: cart => this.cart = cart,
      error: () => this.errorMessage = 'That quantity could not be saved.'
    });
  }

  remove(productId: number): void {
    this.cartService.removeItem(productId).subscribe({
      next: cart => this.cart = cart,
      error: () => this.errorMessage = 'That item could not be removed.'
    });
  }
}
