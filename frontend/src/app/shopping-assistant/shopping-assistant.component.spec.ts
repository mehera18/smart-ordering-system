import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { Product } from '../models/product';
import { ProductService } from '../services/product.service';
import { ShoppingAssistantComponent } from './shopping-assistant.component';

const demoProducts: Product[] = [
  {
    id: 1,
    name: 'Studio Wireless Headphones',
    description: 'Comfortable wireless headphones for clear calls and balanced sound.',
    price: 4299,
    quantity: 12,
    category: 'Audio',
    imageUrl: 'https://example.test/headphones.jpg',
    rating: 4.8,
    reviewCount: 126,
    specifications: [{ label: 'Playtime', value: 'Up to 32 hours' }]
  },
  {
    id: 2,
    name: 'Arc Compact Keyboard',
    description: 'A compact keyboard for a calmer workspace.',
    price: 3890,
    quantity: 8,
    category: 'Workspace',
    imageUrl: 'https://example.test/keyboard.jpg',
    rating: 4.6,
    reviewCount: 59,
    specifications: [{ label: 'Layout', value: 'Compact 75%' }]
  }
];

describe('ShoppingAssistantComponent', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CommonModule, FormsModule],
      declarations: [ShoppingAssistantComponent],
      providers: [{ provide: ProductService, useValue: { getProducts: () => of(demoProducts) } }]
    }).compileComponents();
  });

  it('uses catalogue needs and budget for a recommendation', () => {
    const fixture = TestBed.createComponent(ShoppingAssistantComponent);
    fixture.detectChanges();
    fixture.componentInstance.ask('headphones under 5000');

    expect(fixture.componentInstance.messages[2].text).toContain('Studio Wireless Headphones');
    expect(fixture.componentInstance.messages[2].text).not.toContain('Arc Compact Keyboard');
  });

  it('explains specifications from the local demo catalogue', () => {
    const fixture = TestBed.createComponent(ShoppingAssistantComponent);
    fixture.detectChanges();
    fixture.componentInstance.isOpen = true;
    fixture.detectChanges();
    fixture.componentInstance.ask('What is the playtime for Studio Wireless Headphones?');

    expect(fixture.componentInstance.messages[2].text).toContain('Up to 32 hours');
    expect(fixture.nativeElement.textContent).toContain('Demo assistant · catalogue logic only');
  });
});
