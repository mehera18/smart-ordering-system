import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Cart } from '../models/cart';

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly apiUrl = `${environment.apiBaseUrl}/api/cart`;
  private readonly countSubject = new BehaviorSubject<number>(0);
  readonly itemCount$ = this.countSubject.asObservable();

  constructor(private readonly http: HttpClient) {}

  getCartId(): string {
    let cartId = localStorage.getItem('smartoms-demo-cart');
    if (!cartId) {
      cartId = this.createCartId();
      localStorage.setItem('smartoms-demo-cart', cartId);
    }
    return cartId;
  }

  getCart(): Observable<Cart> {
    return this.http.get<Cart>(`${this.apiUrl}/${this.getCartId()}`).pipe(
      tap(cart => this.countSubject.next(cart.itemCount))
    );
  }

  addItem(productId: number, quantity = 1): Observable<Cart> {
    return this.http.post<Cart>(`${this.apiUrl}/${this.getCartId()}/items`, { productId, quantity }).pipe(
      tap(cart => this.countSubject.next(cart.itemCount))
    );
  }

  updateQuantity(productId: number, quantity: number): Observable<Cart> {
    return this.http.put<Cart>(`${this.apiUrl}/${this.getCartId()}/items/${productId}`, { quantity }).pipe(
      tap(cart => this.countSubject.next(cart.itemCount))
    );
  }

  removeItem(productId: number): Observable<Cart> {
    return this.http.delete<Cart>(`${this.apiUrl}/${this.getCartId()}/items/${productId}`).pipe(
      tap(cart => this.countSubject.next(cart.itemCount))
    );
  }

  clearCart(): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${this.getCartId()}`).pipe(
      tap(() => this.countSubject.next(0))
    );
  }

  resetCart(): void {
    localStorage.removeItem('smartoms-demo-cart');
    this.countSubject.next(0);
  }

  private createCartId(): string {
    if (typeof crypto !== 'undefined' && crypto.getRandomValues) {
      return Array.from(crypto.getRandomValues(new Uint32Array(4)), value => value.toString(16)).join('');
    }
    return `demo-${Date.now()}-${Math.random().toString(36).slice(2)}`;
  }
}
