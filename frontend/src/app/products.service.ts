import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, timeout } from 'rxjs';
import { AuthService } from './auth.service';

export type ProductRequestDTO = {
  name: string;
  price: number;
  description?: string | null;
};

export type ProductResponseDTO = {
  id: number;
  name: string;
  price: number;
  description?: string | null;
  createdBy?: string | null;
};

@Injectable({ providedIn: 'root' })
export class ProductsService {
  private readonly requestTimeoutMs = 10000;

  constructor(private http: HttpClient, private auth: AuthService) {}

  getAll(): Observable<ProductResponseDTO[]> {
    return this.http.get<ProductResponseDTO[]>('/api/products', {
      headers: this.authHeaders()
    }).pipe(timeout(this.requestTimeoutMs));
  }

  create(payload: ProductRequestDTO): Observable<ProductResponseDTO> {
    return this.http.post<ProductResponseDTO>('/api/products', payload, {
      headers: this.authHeaders()
    }).pipe(timeout(this.requestTimeoutMs));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`/api/products/${id}`, {
      headers: this.authHeaders()
    }).pipe(timeout(this.requestTimeoutMs));
  }

  clearLocalError(): void {}

  private authHeaders(): HttpHeaders {
    const token = this.auth.getToken();
    if (!token) return new HttpHeaders();
    return new HttpHeaders({ Authorization: `Bearer ${token}` });
  }
}

