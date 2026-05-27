import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Component, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { TimeoutError } from 'rxjs';
import { AuthService } from './auth.service';
import { ProductsService, type ProductResponseDTO } from './products.service';

@Component({
  selector: 'app-root',
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page">
      <h1>{{ title() }}</h1>
      <p class="subtitle">Zarządzanie produktami z JWT</p>

      <div *ngIf="error()" class="error-box">
        {{ error() }}
      </div>

      <div *ngIf="!auth.hasToken()" class="auth-sections">
        <section class="card">
          <h2>Rejestracja</h2>
          <form class="form-grid" (ngSubmit)="register()">
            <input [(ngModel)]="registerUsername" name="registerUsername" placeholder="Nazwa użytkownika" required />
            <input [(ngModel)]="registerPassword" name="registerPassword" type="password" placeholder="Hasło" required />
            <button type="submit" class="btn-primary" [disabled]="loadingAuth()">Zarejestruj</button>
          </form>
        </section>

        <section class="card">
          <h2>Logowanie</h2>
          <form class="form-grid" (ngSubmit)="login()">
            <input [(ngModel)]="loginUsername" name="loginUsername" placeholder="Nazwa użytkownika" required />
            <input [(ngModel)]="loginPassword" name="loginPassword" type="password" placeholder="Hasło" required />
            <button type="submit" class="btn-primary" [disabled]="loadingAuth()">Zaloguj</button>
          </form>
        </section>
      </div>

      <div *ngIf="auth.hasToken()">
        <section class="card">
          <div class="toolbar">
            <span class="role-badge">{{ role() }}</span>
            <span *ngIf="username()">Zalogowany: <b>{{ username() }}</b></span>
            <button class="btn-secondary" (click)="logout()">Wyloguj</button>
            <button class="btn-secondary" (click)="loadProducts()" [disabled]="loadingList()">Odśwież</button>
          </div>
        </section>

        <section class="card">
          <h2>Dodaj produkt</h2>
          <form class="form-grid" (ngSubmit)="createProduct()">
            <input [(ngModel)]="productName" name="productName" placeholder="Nazwa produktu" required />
            <input [(ngModel)]="productPrice" name="productPrice" type="number" step="0.01" placeholder="Cena" required />
            <input [(ngModel)]="productDescription" name="productDescription" placeholder="Opis produktu" />
            <button type="submit" class="btn-primary" [disabled]="loadingMutation()">Dodaj</button>
          </form>
        </section>

        <section class="card">
          <h2>Produkty</h2>
          <p *ngIf="products().length === 0" class="empty-state">Brak produktów na liście.</p>
          <ul class="product-list">
            <li *ngFor="let p of products()" class="product-item">
              <div class="product-main">
                <div class="product-name">{{ p.name }}</div>
                <div class="product-meta">{{ p.price }} PLN · dodane przez {{ p.createdBy || 'nieznany' }}</div>
                <div class="product-description">{{ p.description || 'Brak opisu' }}</div>
              </div>
              <button
                *ngIf="canDelete(p)"
                class="btn-danger"
                (click)="deleteProduct(p.id)"
                [disabled]="loadingMutation()"
              >
                Usuń
              </button>
            </li>
          </ul>
        </section>
      </div>
    </div>
  `,
  styles: [],
})
export class App {
  protected readonly title = signal('Spring Demo Client');

  loadingAuth = signal(false);
  loadingList = signal(false);
  loadingMutation = signal(false);
  error = signal<string | null>(null);

  role = signal('ROLE_USER');
  username = signal<string | null>(null);
  products = signal<ProductResponseDTO[]>([]);

  registerUsername = '';
  registerPassword = '';

  loginUsername = '';
  loginPassword = '';

  productName = '';
  productPrice: number | null = null;
  productDescription = '';

  constructor(
    public auth: AuthService,
    private productsService: ProductsService
  ) {
    this.syncUserFromToken();
    if (this.auth.hasToken()) {
      this.loadProducts();
    }
  }

  isAdmin(): boolean {
    return this.role() === 'ROLE_ADMIN';
  }

  canDelete(product: ProductResponseDTO): boolean {
    if (this.isAdmin()) return true;
    const currentUser = this.username();
    return !!currentUser && product.createdBy === currentUser;
  }

  private syncUserFromToken(): void {
    this.role.set(this.auth.getRole());
    this.username.set(this.auth.getUsername());
  }

  logout(): void {
    this.auth.logout();
    this.role.set('ROLE_USER');
    this.username.set(null);
    this.products.set([]);
  }

  register(): void {
    this.error.set(null);
    this.loadingAuth.set(true);
    this.productsService.clearLocalError();
    this.auth.register(this.registerUsername, this.registerPassword).subscribe({
      next: () => {
        this.loadingAuth.set(false);
        this.syncUserFromToken();
        this.loadProducts();
      },
      error: (e) => {
        this.loadingAuth.set(false);
        this.error.set(this.extractError(e));
      }
    });
  }

  login(): void {
    this.error.set(null);
    this.loadingAuth.set(true);
    this.auth.login(this.loginUsername, this.loginPassword).subscribe({
      next: () => {
        this.loadingAuth.set(false);
        this.syncUserFromToken();
        this.loadProducts();
      },
      error: (e) => {
        this.loadingAuth.set(false);
        this.error.set(this.extractError(e));
      }
    });
  }

  loadProducts(): void {
    this.error.set(null);
    this.loadingList.set(true);
    this.productsService.getAll().pipe(finalize(() => this.loadingList.set(false))).subscribe({
      next: (items) => {
        this.products.set(items);
      },
      error: (e) => {
        this.error.set(this.extractError(e));
      }
    });
  }

  createProduct(): void {
    if (this.productPrice === null) return;
    this.error.set(null);
    this.loadingMutation.set(true);
    const payload = {
      name: this.productName,
      price: this.productPrice,
      description: this.productDescription || null
    };
    this.productsService.create(payload).pipe(finalize(() => this.loadingMutation.set(false))).subscribe({
      next: (created) => {
        this.products.set([created, ...this.products()]);
        this.productName = '';
        this.productPrice = null;
        this.productDescription = '';
      },
      error: (e) => {
        this.error.set(this.extractError(e));
      }
    });
  }

  deleteProduct(id: number): void {
    this.error.set(null);
    this.loadingMutation.set(true);
    this.productsService.delete(id).pipe(finalize(() => this.loadingMutation.set(false))).subscribe({
      next: () => {
        this.products.set(this.products().filter((p) => p.id !== id));
      },
      error: (e) => {
        this.error.set(this.extractError(e));
      }
    });
  }

  private extractError(e: any): string {
    if (e instanceof TimeoutError || e?.name === 'TimeoutError') {
      return 'Żądanie przekroczyło limit czasu. Sprawdź czy backend działa na porcie 8080.';
    }
    const msg = e?.error?.message || e?.error?.error || e?.message;
    return msg ? String(msg) : 'Wystąpił błąd podczas operacji';
  }
}
