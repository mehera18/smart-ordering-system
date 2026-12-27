import { Component, OnInit } from '@angular/core';
import { CartService } from '../services/cart.service';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent implements OnInit {
  readonly itemCount$ = this.cartService.itemCount$;

  constructor(private readonly cartService: CartService) {}

  ngOnInit(): void {
    this.cartService.getCart().subscribe({ error: () => undefined });
  }
}
