import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { switchMap } from 'rxjs';
import { DemoOrder } from '../models/order';
import { OrderService } from '../services/order.service';

@Component({
  selector: 'app-order-confirmation',
  templateUrl: './order-confirmation.component.html',
  styleUrls: []
})
export class OrderConfirmationComponent implements OnInit {
  order: DemoOrder | null = null;
  errorMessage = '';
  loading = true;

  constructor(private readonly route: ActivatedRoute, private readonly orderService: OrderService) {}

  ngOnInit(): void {
    this.route.paramMap.pipe(switchMap(params => this.orderService.getOrder(params.get('id') || ''))).subscribe({
      next: order => { this.order = order; this.loading = false; },
      error: () => { this.errorMessage = 'We could not find that demo order. It may have expired if the demo database restarted.'; this.loading = false; }
    });
  }
}
