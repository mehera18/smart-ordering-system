export interface Product {
  id: number;
  name: string;
  description: string;
  price: number;
  quantity: number;
  category: string;
  imageUrl: string;
  imageColor?: string;
  rating: number;
  reviewCount: number;
  badge?: string;
  featured?: boolean;
  specifications?: Array<{ label: string; value: string }>;
}