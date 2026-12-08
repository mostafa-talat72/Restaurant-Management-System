# Restaurant Management System

A full-stack restaurant management system built as a final project. It covers the customer journey from sign-up and menu browsing to placing and tracking an order, plus a separate dashboard for staff and administrators.

**Repository:** [mostafa-talat72/Restaurant-Management-System](https://github.com/mostafa-talat72/Restaurant-Management-System)

> **Current stage:** Advanced MVP. The customer app works end-to-end, the admin dashboard has a working staff login and route protection, and the order workflow is actively being developed.

---

## Table of Contents

- [Overview](#overview)
- [Current Status](#current-status)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Features](#features)
- [Order Workflow (In Progress)](#order-workflow-in-progress)
- [Roles and Order Statuses](#roles-and-order-statuses)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Seed Data](#seed-data)
- [API Overview](#api-overview)
- [Known Limitations](#known-limitations)
- [Next Steps](#next-steps)
- [Technical Notes](#technical-notes)
- [Quick Links](#quick-links)

---

## Overview

The project is split into three independent applications:

| Application | Purpose | Port |
|---|---|---|
| **front-end** | Customer app: sign-up, menu, cart, orders, chefs | `4200` |
| **admin-dashboard** | Staff dashboard: login, pending orders | `6060` |
| **back-end** | REST API, database, JWT security, Camunda workflow | `8085` |

All applications communicate through the REST API, with **JWT** used for authentication.

---

## Current Status

### Latest Update (2026-12-08)

- `admin-dashboard` pending-orders is now a pure design preview:
  - `pending-orders.component.ts` is an empty component class with no data, state, or logic.
  - `pending-orders.component.html` keeps the full static layout with hard-coded sample rows.
  - The page is not wired to `GET /orders/pending-orders` yet and is ready for the API work.
- The admin dashboard production build passes after the change.

### Working

- Customer sign-up and login.
- JWT issuance and storage in `sessionStorage`.
- Route protection for the customer app using `AuthGuard`.
- Product listing with categories, search, and pagination.
- Add to cart, update quantity, remove items, and calculate totals.
- Create an order and persist it to the database.
- View the customer's orders, order items, and statuses.
- Staff login through `POST /auth/login-staff`.
- Route protection for the admin dashboard.
- Fully designed Pending Orders screen with a static HTML preview (the component class is empty).
- English/Arabic translations with RTL support in both front-end apps.
- BPMN order process with an automatic validation worker.
- Automatic seeding for roles and order statuses.

### Partially Implemented

| Area | Current State |
|---|---|
| Admin Pending Orders | HTML design preview only; component class is empty and no API calls |
| Admin Logout | Button exists in the header as UI only |
| Admin API Integration | Login works, but there is no auth interceptor yet |
| Order Workflow | Process starts and auto-validation works; task completion APIs are missing |
| Order Service | Some operations are still `TODO` (cancel, delete, get by ID) |
| Contact Page | UI only; the form does not submit to the backend |
| Demo Data | No complete seed for products, categories, chefs, or staff users |
| Automated Tests | Very limited coverage |

---

## Architecture

```mermaid
flowchart LR
    C[Customer App<br/>Angular :4200] -->|REST + JWT| API[Spring Boot API :8085]
    A[Admin Dashboard<br/>Angular :6060] -->|Staff Login + JWT| API
    API --> DB[(Oracle Database<br/>:1521)]
    API -->|Start / Manage Processes| CAM[Camunda 8<br/>REST :8080<br/>gRPC :26500]
    CAM -->|Job Worker| API
```

---

## Tech Stack

### Front-End and Admin Dashboard

- Angular `11.2.x`
- TypeScript `4.1.x`
- Bootstrap `4.6`
- `@ng-bootstrap/ng-bootstrap` `9.1.x`
- `@ngx-translate/core` for internationalization
- Font Awesome
- Jasmine and Karma

### Back-End

- Java `17`
- Spring Boot `4.1.2`
- Spring Web MVC
- Spring Data JPA
- Spring Security
- JWT with `jjwt 0.12.6`
- Bean Validation
- MapStruct `1.5.2`
- Lombok
- Oracle JDBC (`ojdbc17`)
- Camunda 8 (`camunda-spring-boot-3-starter 8.10.0`)
- Maven Wrapper

---

## Features

### Customer App

#### Authentication

- Sign up with `POST /auth/signup`.
- Log in with `POST /auth/login`.
- On success, the app stores:
  - `username`
  - `token`
  - `roles`
- The JWT is attached to requests using `Authorization: Bearer <token>`.
- `Accept-Language` is sent with every request to localize backend errors.

#### Menu and Products

- Product cards with image, name, description, and price.
- Filter products by category.
- Search products by name or description.
- Pagination with a configurable page size.
- Add products to the cart.

#### Cart and Checkout

- View cart items.
- Increase or decrease quantities.
- Remove items.
- Calculate total quantity and total price.
- Create an order.
- Display a success or failure result page.

#### My Orders

- Show only the logged-in customer's orders.
- Display order reference, date, quantity, total, and status.
- Expand an order to view its items.
- Pagination with page-size selection.
- Color-coded status badges.

#### Other Pages

- Chefs page connected to the API.
- Contact page (UI only for now).
- English/Arabic language switcher with RTL support.
- Admin Dashboard link visible after login.

### Admin Dashboard

- Dedicated staff login page.
- Uses `POST /auth/login-staff`.
- The backend rejects accounts with the `CUSTOMER` role.
- Stores the JWT and staff data in `sessionStorage`.
- Protects `/pending-orders` with `AuthGuard`.
- Prevents logged-in staff from visiting the login page using `LoginGuard`.
- Pending Orders page is a static design preview:
  - `pending-orders.component.ts` is an empty class with no data or logic.
  - `pending-orders.component.html` contains the full layout with hard-coded sample rows.
  - Stats, filters, search, table, and pagination are markup only.
- English/Arabic translations and RTL support.
- Logout button is currently UI only and is not wired to the logout logic.

#### Still Needed in the Admin Dashboard

- Connect the orders screen to `GET /orders/pending-orders`.
- Add an `AuthInterceptor` for admin API requests.
- Enable the logout button.
- Add order status action buttons.
- Add pagination, refresh, and error handling.
- Show full order details.

### Back-End

#### Authentication

- Customer sign-up and login.
- Staff login.
- BCrypt password hashing.
- JWT issuance.
- JWT filter on every request except `/auth/**`.
- Unauthorized requests return `401`.

#### Data Management

- **Categories:** read, create, update, delete, bulk operations.
- **Products:** read, search, filter by category, create, update, delete, bulk operations.
- **Chefs:** read, create, update, delete.
- **Contacts:** read, create, delete.
- **Orders:** create, list customer orders, list pending orders based on staff role.

#### Security and Permissions

- Stateless JWT authentication.
- CORS allowed for:
  - `http://localhost:4200`
  - `http://localhost:6060`
- Method security enabled.
- `GET /orders/pending-orders` is available to:
  - `ADMIN`
  - `CASHIER`
  - `KITCHEN`
  - `DELIVERY`

---

## Order Workflow (In Progress)

The order workflow is one of the main areas currently under development.

The BPMN process is defined in:

```text
back-end/src/main/resources/bpmn/orderRequest.bpmn
```

Process ID:

```text
orderRequestProcessId
```

### What Works Today

1. A customer creates an order.
2. The order is saved with status `CREATED`.
3. The backend starts a Camunda process and stores `processInstanceKey`.
4. The `OrderValidationWorker` runs automatically.
5. The worker currently returns `APPROVE` unconditionally.
6. The order status is updated to `PENDING_KITCHEN_REVIEW`.
7. The process stops and waits at the Kitchen Review task.

### Current Workflow State

```mermaid
flowchart LR
    A([Order Created<br/>CREATED]) --> B[Start Camunda Process]
    B --> C[Automatic Validation Worker]
    C --> D[Status: PENDING_KITCHEN_REVIEW]
    D --> E[Process waits at Kitchen Review]

    classDef done fill:#d4edda,stroke:#28a745,color:#155724;
    classDef progress fill:#fff3cd,stroke:#ffc107,color:#856404;

    class A,B,C,D done;
    class E progress;
```

### Target Workflow

```mermaid
flowchart TD
    A([Order Created]) --> B[Start Camunda Process]
    B --> C[Automatic Validation]
    C --> D{Valid?}
    D -->|Approve| E[Kitchen Review]
    D -->|Reject| F([REJECTED_AUTO])
    E --> G{Kitchen Decision}
    G -->|Approve| H[Payment]
    G -->|Reject| I([REJECTED_KITCHEN])
    H --> J{Payment Result}
    J -->|Approve| K[Preparing]
    J -->|Reject| L([REJECTED_PAYMENT])
    K --> M[Out for Delivery]
    M --> N([COMPLETED])

    classDef done fill:#d4edda,stroke:#28a745,color:#155724;
    classDef progress fill:#fff3cd,stroke:#ffc107,color:#856404;

    class A,B,C,D done;
    class E,F,G,H,I,J,K,L,M,N progress;
```

### Workflow Status

| Step | Status | Notes |
|---|---|---|
| Create order | ✅ Done | Saved with status `CREATED` |
| Start Camunda process | ✅ Done | Process instance key stored on the order |
| Automatic validation | ✅ Done | Worker currently always returns `APPROVE` |
| Set `PENDING_KITCHEN_REVIEW` | ✅ Done | Updated by `OrderValidationWorker` |
| Kitchen review | 🟡 In progress | Process waits; no completion API or admin action yet |
| Payment | 🟡 In progress | BPMN task exists; no completion API or UI |
| Preparing | 🟡 In progress | BPMN task exists; no completion API or UI |
| Out for delivery | 🟡 In progress | BPMN task exists; no completion API or UI |
| Completed | 🟡 In progress | BPMN end event exists; status sync not exposed |
| Rejection paths | 🟡 In progress | BPMN paths exist; no APIs or UI actions |
| Cancellation | ❌ Pending | `cancelOrder` is still a `TODO` |

> **Important:** The BPMN defines a `Submit Order` user task, but order creation currently starts the process just before automatic validation, so that task is skipped. The backend must also mirror each workflow step into `ORDERS.order_status_id`; only automatic validation does that today.

### What Remains for the Workflow

- Add endpoints to complete Camunda user tasks.
- Add an endpoint to change order status.
- Add an endpoint to cancel an order and cancel its Camunda process.
- Add Kitchen, Cashier, and Delivery actions to the admin dashboard.
- Replace the hard-coded automatic approval with real validation.
- Keep database order statuses in sync with every workflow step.

---

## Roles and Order Statuses

### Roles

| Role | Scope |
|---|---|
| `CUSTOMER` | Can only view their own orders |
| `ADMIN` | Can view all order statuses |
| `CASHIER` | `PENDING_PAYMENT`, `REJECTED_PAYMENT` |
| `KITCHEN` | `PENDING_KITCHEN_REVIEW`, `PREPARING`, `REJECTED_KITCHEN` |
| `DELIVERY` | `OUT_FOR_DELIVERY` |

### Order Statuses

```text
CREATED
PENDING_SUBMIT
PENDING_KITCHEN_REVIEW
PENDING_PAYMENT
PREPARING
OUT_FOR_DELIVERY
COMPLETED
REJECTED_AUTO
REJECTED_KITCHEN
REJECTED_PAYMENT
CANCELLED
```

---

## Project Structure

```text
Restaurant Management System/
│
├── front-end/                   # Customer application
│   └── src/
│       ├── app/componants/      # Pages and components
│       ├── guard/               # Route guards
│       ├── interceptor/         # JWT and Accept-Language
│       ├── model/               # Models
│       ├── service/             # API services
│       └── assets/i18n/         # en.json / ar.json
│
├── admin-dashboard/             # Staff dashboard
│   └── src/
│       ├── app/componants/      # Header / Footer / Login / Pending Orders
│       ├── gaurd/               # Route guards
│       ├── service/             # Auth service
│       └── assets/i18n/         # en.json / ar.json
│
├── back-end/                    # Spring Boot API
│   └── src/main/
│       ├── java/.../
│       │   ├── config/          # Security, CORS, seeders, Camunda deployment
│       │   ├── controller/      # REST controllers
│       │   ├── dto/
│       │   ├── exception/
│       │   ├── helper/
│       │   ├── mapper/
│       │   ├── model/
│       │   ├── repo/
│       │   └── service/
│       └── resources/
│           ├── application.yaml
│           ├── bpmn/orderRequest.bpmn
│           └── i18n/
│
└── README.md
```

---

## Getting Started

### Prerequisites

- **Node.js and npm**
- **Java 17**
- **Oracle Database**
- **Camunda 8 Self-Managed**
- **Maven**, or the included Maven Wrapper

> The Angular scripts already set `NODE_OPTIONS=--openssl-legacy-provider` for compatibility with modern Node versions.

### 1. Configure the Database

Update the connection settings in:

```text
back-end/src/main/resources/application.yaml
```

Current development configuration:

```yaml
spring:
  datasource:
    url: jdbc:oracle:thin:@//localhost:1521/orclpdb
    username: EWALLET
    password: 123456
```

Hibernate is configured with:

```yaml
jpa:
  hibernate:
    ddl-auto: update
```

Tables are created or updated automatically.

> Move database credentials and the JWT secret to environment variables before using this in production.

### 2. Start Camunda

The project expects Camunda 8 Self-Managed at:

- REST: `http://localhost:8080`
- gRPC: `http://localhost:26500`

Start Camunda before the backend so the BPMN deployment and job worker can connect.

### 3. Start the Back-End

```powershell
cd back-end
.\mvnw.cmd spring-boot:run
```

On Linux/macOS:

```bash
cd back-end
./mvnw spring-boot:run
```

The API runs at:

```text
http://localhost:8085
```

### 4. Start the Customer App

```powershell
cd front-end
npm install
npm start
```

Runs at:

```text
http://localhost:4200
```

### 5. Start the Admin Dashboard

```powershell
cd admin-dashboard
npm install
npm start
```

Runs at:

```text
http://localhost:6060
```

### 6. Build

```powershell
cd front-end
npm run build
```

```powershell
cd admin-dashboard
npm run build
```

```powershell
cd back-end
.\mvnw.cmd clean package
```

---

## Seed Data

The backend automatically seeds:

- Roles:
  - `ADMIN`
  - `CUSTOMER`
  - `CASHIER`
  - `KITCHEN`
  - `DELIVERY`
- Order statuses.
- Role-to-order-status mappings.

### Not Seeded Automatically

- Products.
- Categories.
- Chefs.
- Staff accounts.

### Creating a Staff Account for Testing

1. Sign up normally from the customer app. The account will have the `CUSTOMER` role.
2. Change the account's role in the database to `ADMIN`, `CASHIER`, `KITCHEN`, or `DELIVERY`.
3. Log in from:

```text
http://localhost:6060/login
```

> The staff login endpoint rejects accounts with the `CUSTOMER` role.

---

## API Overview

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/auth/signup` | Create a customer account |
| `POST` | `/auth/login` | Customer login |
| `POST` | `/auth/login-staff` | Staff login |

### Products

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/products?page=1&size=10` | List products |
| `GET` | `/products/{id}` | Get one product |
| `GET` | `/products/category/{categoryId}` | Get products by category |
| `GET` | `/products/search?key=...` | Search products |
| `POST` | `/products` | Create a product |
| `PUT` | `/products` | Update a product |
| `DELETE` | `/products?id=...` | Delete a product |

### Categories

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/categories` | List categories |
| `GET` | `/categories/{id}` | Get one category |
| `POST` | `/categories` | Create a category |
| `PUT` | `/categories` | Update a category |
| `DELETE` | `/categories?id=...` | Delete a category |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/orders` | Create an order |
| `GET` | `/orders/my-orders` | List the current user's orders |
| `GET` | `/orders/pending-orders` | List pending orders for staff |

### Chefs and Contacts

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/chefs` | List chefs |
| `POST` | `/chefs` | Create a chef |
| `PUT` | `/chefs` | Update a chef |
| `DELETE` | `/chefs?id=...` | Delete a chef |
| `GET` | `/contacts` | List contact information |
| `POST` | `/contacts` | Create contact information |
| `DELETE` | `/contacts?id=...` | Delete contact information |

> Every endpoint except `/auth/**` requires `Authorization: Bearer <token>`.

---

## Known Limitations

- The admin dashboard does not load orders from the API yet; the pending-orders component class is empty and the page is static HTML.
- The admin dashboard has no auth interceptor.
- The admin logout button is UI only.
- There is no API or UI for completing workflow tasks.
- Some `OrderService` operations are still `TODO`:
  - `getOrdersByStatus`
  - `getOrderById`
  - `getOrderByProcessInstanceKey`
  - `updateTotals`
  - `cancelOrder`
  - `deleteOrder`
- The automatic validation worker always returns `APPROVE`.
- Role restrictions for product, category, and chef CRUD are incomplete; any authenticated user can currently access them.
- There is no complete demo-data seed.
- The contact page is UI only.
- Automated test coverage is limited.

---

## Next Steps

1. Connect the admin dashboard to `GET /orders/pending-orders`.
2. Add an `AuthInterceptor` to the admin dashboard.
3. Enable logout and session cleanup.
4. Add endpoints for Camunda task completion and order status changes.
5. Add Kitchen, Payment, and Delivery actions to the admin dashboard.
6. Complete the missing `OrderService` methods.
7. Add seed data for products, categories, chefs, and staff accounts.
8. Connect the contact page to the API.
9. Enforce role-based authorization for CRUD operations.
10. Add unit and integration tests.
11. Add optional Docker Compose support for Oracle and Camunda.

---

## Technical Notes

- The public API uses **1-based page numbers**; `RepoHelper` converts them to Spring's 0-based pages.
- The backend returns a `Page` with:
  - `content`
  - `totalElements`
  - `totalPages`
  - `number`
- The front-end adds `1` to `number` before displaying the current page.
- The JWT is stored in `sessionStorage` and attached by the interceptor.
- Backend error messages support English and Arabic through `Accept-Language`.
- CORS is currently limited to the local development origins.
- The JWT secret and database credentials in `application.yaml` are for development only.

---

## Quick Links

| Service | URL |
|---|---|
| Customer App | http://localhost:4200 |
| Admin Dashboard | http://localhost:6060 |
| Back-End API | http://localhost:8085 |
| Camunda REST | http://localhost:8080 |
| Oracle DB | `localhost:1521/orclpdb` |

---

## Summary

The project has reached a working MVP for the customer journey, with a solid backend foundation and JWT security. The main focus now is completing the admin dashboard and the Camunda order workflow, including task completion, status transitions, and staff actions.
