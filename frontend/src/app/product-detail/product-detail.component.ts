import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { switchMap } from 'rxjs';
import { Product } from '../models/product';
import { CartService } from '../services/cart.service';
import { ProductService } from '../services/product.service';

@Component({
  selector: 'app-product-detail',
  templateUrl: './product-detail.component.html',
  styleUrls: []
})
export class ProductDetailComponent implements OnInit {
  product: Product | null = null;
  loading = true;
  errorMessage = '';
  added = false;
  quantity = 1;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly productService: ProductService,
    private readonly cartService: CartService
  ) {}

  ngOnInit(): void {
    this.route.paramMap.pipe(switchMap(params => this.productService.getProduct(Number(params.get('id'))))).subscribe({
      next: product => { this.product = product; this.loading = false; },
      error: () => { this.errorMessage = 'We could not find that product.'; this.loading = false; }
    });
  }

  addToCart(): void {
    if (!this.product) return;
    this.cartService.addItem(this.product.id, this.quantity).subscribe({
      next: () => { this.added = true; window.setTimeout(() => this.added = false, 2600); },
      error: () => this.errorMessage = 'We could not update your demo cart. Please try again.'
    });
  }
}
