import { CartItem } from './cart';

export interface PlaceOrderRequest {
  cartId: string;
}

export interface DemoOrder {
  id: string;
  orderNumber: string;
  status: string;
  createdAt: string;
  items: CartItem[];
  itemCount: number;
  total: number;
}
