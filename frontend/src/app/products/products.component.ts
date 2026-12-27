import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { CartService } from '../services/cart.service';
import { ProductService } from '../services/product.service';
import { Product } from '../models/product';

@Component({
  selector: 'app-products',
  templateUrl: './products.component.html',
  styleUrls: ['./products.component.css']
})
export class ProductsComponent implements OnInit {
  products: Product[] = [];
  searchTerm = '';
  selectedCategory = 'All';
  isLoading = false;
  errorMessage = '';
  addedProductName = '';

  constructor(
    private readonly productService: ProductService,
    private readonly cartService: CartService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.loadProducts();
  }

  get categories(): string[] {
    return ['All', ...Array.from(new Set(this.products.map(product => product.category)))];
  }

  get filteredProducts(): Product[] {
    const query = this.searchTerm.trim().toLowerCase();
    return this.products.filter(product => {
      const matchesCategory = this.selectedCategory === 'All' || product.category === this.selectedCategory;
      const matchesSearch = !query || `${product.name} ${product.description} ${product.category}`.toLowerCase().includes(query);
      return matchesCategory && matchesSearch;
    });
  }

  loadProducts(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.productService.getProducts().subscribe({
      next: products => {
        this.products = products;
        this.isLoading = false;
      },
      error: () => {
        this.errorMessage = 'The demo catalogue is taking a moment. Please check that the SmartOMS showcase API is running.';
        this.isLoading = false;
      }
    });
  }

  addToCart(product: Product, event: Event): void {
    event.preventDefault();
    event.stopPropagation();
    this.cartService.addItem(product.id).subscribe({
      next: () => {
        this.addedProductName = product.name;
        window.setTimeout(() => this.addedProductName = '', 2400);
      },
      error: () => this.errorMessage = 'We could not update your demo cart. Please try again.'
    });
  }

  openProduct(product: Product): void {
    this.router.navigate(['/products', product.id]);
  }
}