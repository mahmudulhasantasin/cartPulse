# CartPulse — Smart Multi-Vendor E-Commerce Platform (Slim Submission Version)

![Java](https://img.shields.io/badge/Java-27-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.3-brightgreen)
![MySQL](https://img.shields.io/badge/Database-MySQL%208.0%20(FreeDB)-blue)
![Frontend](https://img.shields.io/badge/Frontend-HTML5%20%7C%20CSS3%20%7C%20Vanilla%20JS-yellow)

**CartPulse** is a multi-vendor e-commerce web application built for the **CSE 222 Object Oriented Programming** course project (Team GAMMA, 5th Semester, DIU). This repository is the slim submission version: **36 Java files, 1,491 lines** in `src/main/java`, keeping the core commerce flow almost identical to the full version.

## Features kept in this version

- Guest catalog with keyword search, category/price/rating/stock filters, sorting and pagination
- Customer / Seller / Admin roles with BCrypt passwords and stateless JWT authentication
- Persistent cart, promo codes (`WELCOME10` = 10% off ≥ $30, `SAVE15` = $15 off ≥ $100) with Strategy + Factory discount engine
- Atomic multi-seller checkout: pessimistic product locking (`SELECT ... FOR UPDATE`), one order per seller, proportional discount split, stock deduct, cart clear — all in one transaction
- Order lifecycle state machine in the `OrderStatus` enum (`PENDING → CONFIRMED → PACKED → SHIPPED → DELIVERED`), pre-shipment cancellation with automatic stock restoration
- Seller product management (create/update/toggle via edit forms, order fulfilment) — restock is done by editing stock quantity
- Seeded demo catalog (12 products), categories, promos and demo accounts

## Removed in the slim version (vs the full prototype)

Verified-buyer reviews, inventory audit logs, seller/admin analytics charts, and the admin management panel were removed to keep the submission codebase focused (~1,500 lines). The frontend was adjusted accordingly (no review section, no analytics calls, admin users land on the storefront).

## Tech stack

- **Backend:** Java 27, Spring Boot 4.1.3 (WebMVC, Data JPA, Security, Validation), Lombok, Maven Wrapper
- **Database:** MySQL 8.0 on FreeDB (free) via environment variables; `ddl-auto=update` creates the schema
- **Frontend:** HTML5, CSS3, Vanilla JS (`fetch` + Bearer JWT), deployed free on Vercel
- **Backend hosting:** Render free Docker web service (`render.yaml`, `Dockerfile`)

## OOP concepts demonstrated

Encapsulation (private entity fields, DTO records hiding `passwordHash`), Abstraction (`DiscountStrategy` interface), Inheritance (strategies extend `AbstractDiscountStrategy`, custom exceptions extend `RuntimeException`), Polymorphism (Strategy + Factory dispatch), Template Method (`final calculateDiscount()` with abstract `computeDiscount()`), Generics (`PageResponse<T>`), Composition (`Order` owns `OrderItem`s), Association (`Product` → seller/category), Enum state machine (`OrderStatus.canTransitionTo` / `isCancellable`).

## Run locally

```powershell
Copy-Item .env.example .env   # fill DB_HOST / DB_DATABASE / DB_USERNAME / DB_PASSWORD (FreeDB or localhost MySQL)
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
# open http://localhost:8081
```

Demo accounts (seeded on first run against an empty database):

| Role | Email | Password |
| :--- | :--- | :--- |
| Customer | `customer@cartpulse.dev` | `customer123` |
| Seller | `seller@cartpulse.dev` | `seller123` |
| Admin | `admin@cartpulse.dev` | `admin123` |

## Project structure

```text
src/main/java/com/cartpulse/
  CartPulseApplication.java   entry point
  model/       User, Product, Category, Cart, CartItem, Order, OrderItem, PromoCode + enums (Lombok)
  discount/    DiscountStrategy, AbstractDiscountStrategy, 2 strategies, Factory
  dto/         ApiDtos (merged records), PageResponse<T>
  repository/  Spring Data JPA interfaces (lock + fetch-join queries)
  service/     ShopService (auth+cart+promo+order), ProductService, DataSeeder
  controller/  ShopController (catalog/cart/orders/seller), AuthController
  exception/   ApiExceptions (nested), ApiError, GlobalExceptionHandler
  security/    SecurityConfig, JwtTokenProvider, JwtAuthenticationFilter, CustomUserDetails(+Service)
frontend/      HTML pages + css/styles.css + js/ modules (api.js normalizes entity responses)
```
