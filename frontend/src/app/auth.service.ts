import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, timeout } from 'rxjs';

type AuthResponseDTO = {
  token: string;
};

type RegisterRequestDTO = {
  username: string;
  password: string;
};

type LoginRequestDTO = {
  username: string;
  password: string;
};

@Injectable({ providedIn: 'root' })
export class AuthService {
  private tokenKey = 'token';
  private readonly requestTimeoutMs = 10000;

  constructor(private http: HttpClient) {}

  hasToken(): boolean {
    return !!this.getToken();
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
  }

  getRole(): string {
    const token = this.getToken();
    if (!token) return 'ROLE_USER';
    const payload = this.decodePayload(token);
    return payload?.role || 'ROLE_USER';
  }

  getUsername(): string | null {
    const token = this.getToken();
    if (!token) return null;
    const payload = this.decodePayload(token);
    return payload?.sub || null;
  }

  register(username: string, password: string): Observable<AuthResponseDTO> {
    const payload: RegisterRequestDTO = { username, password };
    return this.http
      .post<AuthResponseDTO>('/api/auth/register', payload)
      .pipe(timeout(this.requestTimeoutMs), tap((r) => this.setToken(r.token)));
  }

  login(username: string, password: string): Observable<AuthResponseDTO> {
    const payload: LoginRequestDTO = { username, password };
    return this.http
      .post<AuthResponseDTO>('/api/auth/login', payload)
      .pipe(timeout(this.requestTimeoutMs), tap((r) => this.setToken(r.token)));
  }

  private setToken(token: string): void {
    localStorage.setItem(this.tokenKey, token);
  }

  private decodePayload(token: string): any {
    const parts = token.split('.');
    if (parts.length !== 3) return null;
    let base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
    const pad = base64.length % 4;
    if (pad) base64 += '='.repeat(4 - pad);
    const decoded = atob(base64);
    return JSON.parse(decoded);
  }
}

