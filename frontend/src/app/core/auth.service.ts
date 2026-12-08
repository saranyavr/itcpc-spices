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
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private readonly TOKEN_KEY = 'spices_token';
  private readonly ROLE_KEY = 'spices_role';

  login(identifier: string, password: string) {
    return this.http
      .post<LoginResponse>(`${API_URL}/auth/login`, { identifier, password })
      .pipe(
        tap((res) => {
          localStorage.setItem(this.TOKEN_KEY, res.accessToken);
          localStorage.setItem(this.ROLE_KEY, res.role);
        }),
      );
  }

  get token(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  get role(): string | null {
    return localStorage.getItem(this.ROLE_KEY);
  }

  isLoggedIn(): boolean {
    return !!this.token;
  }

  logout(): void {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.ROLE_KEY);
  }
}