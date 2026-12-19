import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { API_URL } from './api.config';
import { unwrap } from './api.util';
import { AppNotification, AppUser, Auction, PayoutAccount, PayoutAccountBody, PayoutBody, PriceEntry, Wallet, WalletTransaction, Withdrawal } from './models';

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

  // own profile (all roles)
  me() { return this.get<AppUser>('/users/me'); }
  updateMe(body: { fullName: string; email: string; phoneNumber: string }) { return this.put<AppUser>('/users/me', body); }

  changePassword(body: { currentPassword: string; newPassword: string }) { return this.put<{ message: string }>('/users/me/password', body); }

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

  // wallet: seller (OWNER) sees only their own
  myWallet() { return this.get<Wallet>('/wallet/me'); }
  myWalletTransactions(page = 0, size = 20) {
    return this.get<WalletTransaction[]>('/wallet/me/transactions', { page: String(page), size: String(size) });
  }

  // seller cash-out: bank / UPI, withdraw (automatic payout), history
  payoutAccount() { return this.get<PayoutAccount>('/wallet/me/payout-account'); }
  savePayoutAccount(body: PayoutAccountBody) { return this.put<PayoutAccount>('/wallet/me/payout-account', body); }
  withdraw(amountPaise: number) { return this.post<Withdrawal>('/wallet/me/withdrawals', { amountPaise }); }
  myWithdrawals(page = 0, size = 10) {
    return this.get<Withdrawal[]>('/wallet/me/withdrawals', { page: String(page), size: String(size) });
  }

  // wallet: admin watches all withdrawals
  allWithdrawals(page = 0, size = 15) {
    return this.get<Withdrawal[]>('/wallet/withdrawals', { page: String(page), size: String(size) });
  }

  // wallet: admin, any seller
  sellerWallet(sellerId: number) { return this.get<Wallet>(`/wallet/seller/${sellerId}`); }
  sellerWalletTransactions(sellerId: number, page = 0, size = 20) {
    return this.get<WalletTransaction[]>(`/wallet/seller/${sellerId}/transactions`, { page: String(page), size: String(size) });
  }
  recordPayout(sellerId: number, body: PayoutBody) { return this.post<Wallet>(`/wallet/seller/${sellerId}/payouts`, body); }
}
