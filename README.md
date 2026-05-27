# Spring Boot REST API (JWT) + Angular client

## Wymagania
- Java 21+
- Maven
- Node.js 18+

## Backend (Spring Boot)

### Uruchomienie
Z katalogu głównego repo:

```bash
./mvnw spring-boot:run
```

Na Windows:
```bash
mvnw.cmd spring-boot:run
```
Backend startuje domyślnie na `http://localhost:8080`.

### Konta startowe
- `admin` / `admin123` z rolą `ROLE_ADMIN`

Użytkowników można też tworzyć przez endpoint rejestracji.

### API (najważniejsze)
- `POST /api/auth/register` -> token JWT
- `POST /api/auth/login` -> token JWT
- `GET /api/products` -> lista produktów
- `POST /api/products` -> dodanie produktu
- `PUT /api/products/{id}` -> aktualizacja produktu
- `DELETE /api/products/{id}` -> tylko `ROLE_ADMIN`

### Events
Po utworzeniu produktu publishowany jest `ProductCreatedEvent`.
W konsoli logów aplikacji backendowej widać wpis z `ProductEventListener`.

## Frontend (Angular)

### Uruchomienie
W katalogu `frontend/`:

```bash
npm install
npm start
```

Aplikacja otwiera się na `http://localhost:4200/`.
Używany jest proxy `frontend/proxy.conf.json`, które przekierowuje `/api` na `http://localhost:8080`.


## Testy
```bash
mvn test
```


