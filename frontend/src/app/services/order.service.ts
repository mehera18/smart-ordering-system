import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { DemoOrder, PlaceOrderRequest } from '../models/order';

@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly apiUrl = `${environment.apiBaseUrl}/api/orders`;

  constructor(private readonly http: HttpClient) {}

  placeOrder(request: PlaceOrderRequest): Observable<DemoOrder> {
    return this.http.post<DemoOrder>(this.apiUrl, request);
  }

  getOrder(id: string): Observable<DemoOrder> {
    return this.http.get<DemoOrder>(`${this.apiUrl}/${encodeURIComponent(id)}`);
  }
}
