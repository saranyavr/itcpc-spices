import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { API_URL } from './api.config';
import { unwrap } from './api.util';
import { AppNotification, AppUser, Auction, PriceEntry, SellerWallet, Withdrawal } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  private get<T>(path: string, params?: Record<string, string>): Observable<T> {
    return this.http.get<any>(`${API_URL}${path}`, { params }).pipe(map((r) => unwrap<T>(r)));
  }
  private post<T>(path: string, body: unknown): Observable<T> {
    return this.http.post<any>(`${API_URL}${path}`, body).pipe(map((r) => unwrap<T>(r)));
  }
  private put<T>(path: string, body: unknown): Observable<T> {
    return this.http.put<any>(`${API_URL}${path}`, body).pipe(map((r) => unwrap<T>(r)));
  }
  private patch<T>(path: string, body: unknown): Observable<T> {
    return this.http.patch<any>(`${API_URL}${path}`, body).pipe(map((r) => unwrap<T>(r)));
  }

  // pricing
  prices(from: string, to: string) { return this.get<PriceEntry[]>('/prices', { from, to }); }
  latestPrice() { return this.get<PriceEntry>('/prices/latest'); }
  createPrice(body: { priceDate: string; openPrice: number }) { return this.post<PriceEntry>('/prices', body); }
  closePrice(date: string, closePrice: number) { return this.put<PriceEntry>(`/prices/${date}/close`, { closePrice }); }

  // notifications
  notifications() { return this.get<AppNotification[]>('/notifications'); }

  // payment / seller wallet
  sellerWallet() { return this.get<SellerWallet>('/payment/wallet'); }
  requestWithdrawal(amount: number) { return this.post<Withdrawal>('/payment/withdrawals', { amount }); }
  myWithdrawals() { return this.get<Withdrawal[]>('/payment/withdrawals/my'); }

  // users (admin only)
  users(status?: string) { return this.get<AppUser[]>('/users', status ? { status } : undefined); }
  setUserStatus(id: number, status: string) { return this.patch<AppUser>(`/users/${id}/status`, { status }); }

  // auctions
  auctions() { return this.get<Auction[]>('/auctions'); }
  createAuction(body: unknown) { return this.post<Auction>('/auctions', body); }
  cancelAuction(id: number) {
    return this.http.put(`${API_URL}/auctions/${id}/cancel`, {}, { responseType: 'text' });
  }

  // inventory, billing, reporting (DTO shapes: check Swagger)
  inventory() { return this.get<any[]>('/inventory'); }
  createLot(body: unknown) { return this.post<any>('/inventory', body); }
  bills() { return this.get<any[]>('/billing'); }
  createBill(body: unknown) { return this.post<any>('/billing', body); }
  setBillStatus(id: number, status: string) { return this.patch<any>(`/billing/${id}/status`, { status }); }
  reports() { return this.get<any[]>('/reporting'); }
  createReport(body: unknown) { return this.post<any>('/reporting', body); }
}