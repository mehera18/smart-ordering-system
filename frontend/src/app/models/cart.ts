import { Product } from './product';

export interface CartItem {
  product: Product;
  quantity: number;
  lineTotal: number;
}

export interface Cart {
  cartId: string;
  items: CartItem[];
  itemCount: number;
  subtotal: number;
}
