import { Component, OnInit } from '@angular/core';
import { Product } from '../models/product';
import { ProductService } from '../services/product.service';

interface ChatMessage { role: 'assistant' | 'customer'; text: string; }

@Component({
  selector: 'app-shopping-assistant',
  templateUrl: './shopping-assistant.component.html',
  styleUrls: []
})
export class ShoppingAssistantComponent implements OnInit {
  isOpen = false;
  draft = '';
  products: Product[] = [];
  messages: ChatMessage[] = [{ role: 'assistant', text: 'Hi! Tell me what you’re looking for, your budget, or two products you’d like to compare.' }];

  constructor(private readonly productService: ProductService) {}

  ngOnInit(): void {
    this.productService.getProducts().subscribe({ next: products => this.products = products, error: () => this.products = [] });
  }

  ask(prompt = this.draft): void {
    const question = prompt.trim();
    if (!question) return;
    this.messages.push({ role: 'customer', text: question });
    this.messages.push({ role: 'assistant', text: this.reply(question) });
    this.draft = '';
    setTimeout(() => {
      const history = document.querySelector('.assistant-messages');
      if (history) history.scrollTop = history.scrollHeight;
    });
  }

  private reply(question: string): string {
    const text = question.toLowerCase();
    if (!this.products.length) return 'I can help with product discovery once the demo catalogue is available. The assistant uses built-in demo logic and does not call an AI service.';

    if (text.includes('compare')) {
      const matched = this.products.filter(product => text.includes(product.name.toLowerCase()));
      if (matched.length >= 2) return matched.slice(0, 3).map(product => `${product.name}: ₹${product.price.toLocaleString('en-IN')}, rated ${product.rating}/5. ${product.description}`).join('\n\n');
      return 'Tell me the names of two products from the collection and I’ll compare their price, rating, and key details.';
    }

    if (/order|delivery|shipping|status/.test(text)) return 'This is a demo checkout, so no parcel is shipped. After placing a sample order, keep its confirmation page to see the demo order ID and status.';

    const budgetMatch = text.match(/(?:under|below|within|budget of|₹|rs\.?\s*)(\d[\d,]*)/i);
    const budget = budgetMatch ? Number(budgetMatch[1].replace(/,/g, '')) : null;
    if (/spec|feature|battery|playtime|sensor|display|what does it have/.test(text)) {
      const product = this.products.find(item => text.includes(item.name.toLowerCase())
        || item.name.toLowerCase().split(/\s+/).some(word => word.length > 3 && text.includes(word)));
      if (product?.specifications?.length) {
        return `${product.name} details: ${product.specifications.map(specification => `${specification.label}: ${specification.value}`).join('; ')}.`;
      }
      return 'Which product would you like details for? I can explain the specifications listed in its catalogue entry.';
    }

    const stopWords = new Set(['the', 'and', 'for', 'with', 'under', 'below', 'within', 'budget', 'show', 'find', 'recommend', 'suggest', 'something', 'good', 'best', 'me', 'my', 'a', 'an', 'to', 'of', 'in', 'is', 'what', 'please', 'around']);
    const terms = text.split(/[^a-z0-9]+/).filter(term => term.length > 2 && !stopWords.has(term) && !/^\d+$/.test(term));
    const needs: Record<string, string[]> = {
      commut: ['audio', 'wearables'], travel: ['photography', 'audio'], work: ['workspace', 'audio'],
      desk: ['workspace'], focus: ['workspace', 'audio'], music: ['audio'], calls: ['audio'],
      run: ['active life', 'wearables'], exercise: ['active life', 'wearables'], fitness: ['active life', 'wearables'],
      photo: ['photography'], camera: ['photography'], outdoors: ['active life', 'audio']
    };
    const needCategories = Object.entries(needs).filter(([term]) => text.includes(term)).flatMap(([, categories]) => categories);
    const matchingProducts = this.products.filter(product => {
      const details = `${product.name} ${product.category} ${product.description}`.toLowerCase();
      return terms.some(term => details.includes(term)) || needCategories.some(category => product.category.toLowerCase().includes(category));
    });
    let picks = matchingProducts.length ? matchingProducts : (terms.length || needCategories.length ? [] : this.products);
    if (budget !== null) {
      picks = picks.filter(product => product.price <= budget);
      if (!picks.length && matchingProducts.length) {
        picks = this.products.filter(product => product.price <= budget);
      }
      if (!picks.length) return `I couldn’t find a catalogue pick under ₹${budget.toLocaleString('en-IN')}. Want to stretch the budget or browse a category?`;
      return `For ${matchingProducts.length ? 'that need and ' : ''}a budget up to ₹${budget.toLocaleString('en-IN')}, I’d shortlist ${picks.sort((a, b) => b.rating - a.rating).slice(0, 3).map(product => `${product.name} (₹${product.price.toLocaleString('en-IN')})`).join(', ')}. These are catalogue-based demo picks, ranked by rating.`;
    }

    const matches = picks.slice(0, 3);
    if (matches.length) return `Here are a few good matches: ${matches.map(product => `${product.name} — ₹${product.price.toLocaleString('en-IN')} (${product.rating}/5)`).join('; ')}. Open a product card for its specifications.`;
    if (/spec|detail|feature/.test(text)) return 'Tell me which product you have in mind and I can point out its listed specifications.';
    return 'I can help you find products, compare two items, or make a budget shortlist. Try “headphones under 5000” or “compare [product] and [product]”.';
  }
}
