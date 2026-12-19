import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs';
import { API_URL } from './api.config';

interface LoginResponse {
  accessToken: string;
  tokenType: string;
  userId: number;
  email: string;
  role: string;
  traderType?: string | null;
}

export interface RegisterBody {
  fullName: string;
  email: string;
  phoneNumber: string;
  traderType: string;
  username: string;
  password: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private readonly K = { token: 'spices_token', role: 'spices_role', email: 'spices_email', uid: 'spices_uid', trader: 'spices_trader' };

  login(identifier: string, password: string) {
    return this.http.post<LoginResponse>(`${API_URL}/auth/login`, { identifier, password }).pipe(
      tap((res) => {
        localStorage.setItem(this.K.token, res.accessToken);
        localStorage.setItem(this.K.role, res.role);
        localStorage.setItem(this.K.email, res.email ?? '');
        localStorage.setItem(this.K.uid, String(res.userId ?? ''));
        localStorage.setItem(this.K.trader, res.traderType ?? '');
      }),
    );
  }

  forgotPassword(identifier: string) {
    return this.http.post(`${API_URL}/auth/forgot-password`, { identifier });
  }

  resetPassword(body: { identifier: string; otp: string; newPassword: string }) {
    return this.http.post(`${API_URL}/auth/reset-password`, body);
  }

  register(body: RegisterBody) {
    return this.http.post(`${API_URL}/auth/register`, body);
  }

  get token(): string | null { return localStorage.getItem(this.K.token); }
  get role(): string | null { return localStorage.getItem(this.K.role); }
  get email(): string { return localStorage.getItem(this.K.email) ?? ''; }
  setEmail(v: string) { localStorage.setItem(this.K.email, v ?? ''); }
  get userId(): number | null {
    const v = localStorage.getItem(this.K.uid);
    return v ? Number(v) : null;
  }
  get isAdmin(): boolean { return this.role === 'ADMIN'; }
  get traderType(): string { return localStorage.getItem(this.K.trader) ?? ''; }
  /** Seller = OWNER, or a TRADER who registered as SELLER or BOTH. */
  get isSeller(): boolean {
    const role = (this.role ?? '').toUpperCase().replace(/^ROLE_/, '');
    const type = this.traderType.toUpperCase();
    return role === 'OWNER' || role === 'SELLER' || (role === 'TRADER' && ['SELLER', 'BOTH'].includes(type));
  }
  get canEdit(): boolean { return ['ADMIN', 'AUCTIONEER'].includes(this.role ?? ''); }

  isLoggedIn(): boolean { return !!this.token; }

  logout(): void {
    Object.values(this.K).forEach((k) => localStorage.removeItem(k));
  }
}
