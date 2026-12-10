# Restaurant Management System

A full-stack restaurant management system built as a final project. It covers the customer journey from sign-up and menu browsing to placing and tracking an order, plus a separate dashboard for staff and administrators.

**Repository:** [mostafa-talat72/Restaurant-Management-System](https://github.com/mostafa-talat72/Restaurant-Management-System)

> **Current stage:** Advanced MVP. The customer app works end-to-end, the admin dashboard has a working staff login, protected routes, an API-driven pending-orders list, an order-details page with wired task actions, and the backend can complete the Camunda user tasks. The remaining workflow work is mostly admin UX and edge-case hardening.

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
| **admin-dashboard** | Staff dashboard: login, pending orders, order details | `6060` |
| **back-end** | REST API, database, JWT security, Camunda workflow | `8085` |

All applications communicate through the REST API, with **JWT** used for authentication.

---

## Current Status

### Latest Update (2026-12-10)

- Added `POST /orders/complete-task/{orderId}`. It completes the open Camunda user task for the order's current status, passes the approval variable when the step needs one, and mirrors the next status into `ORDERS.order_status_id`.
- The task-completion flow handles `PENDING_KITCHEN_REVIEW`, `PENDING_PAYMENT`, `PREPARING`, and `OUT_FOR_DELIVERY`, including the kitchen and payment rejection paths.
- Wired the order-details Accept/Reject buttons to the new endpoint through `OrderService.completeTask`, and added a `TaskDecision` model plus a matching service method in the admin dashboard.
- Fixed the order workflow switch to use the `OrderStatusCode` enum. Case labels cannot call `Enum.name()` because they must be compile-time constants.
- Added English and Arabic messages for missing processes, invalid task decisions, role/status mismatches, and unavailable tasks.
- The same Accept/Reject buttons are reused for every order status. Dedicated preparation/delivery actions, loading/disabled states, and action-specific error messages are still needed.
- The admin pending-orders table now renders live data from `GET /orders/pending-orders`, including status badges, a page-size selector, and server-side pagination. The View action opens a dedicated order-details page.
- Added a guarded `/order-details/:id` page. The order header and line items come from the new `GET /orders/order-details/{id}` endpoint; customer, payment, timeline, metadata, and totals remain static.
- Hardened the order-details template against missing data, fixed product image paths to resolve from the app's `assets` folder, and made admin API error handlers null-safe.
- Implemented `getOrderById` and restricted the staff order-details endpoint to `ADMIN`, `CASHIER`, `KITCHEN`, and `DELIVERY`.
- Added springdoc-openapi `3.1.1` with Swagger UI at `/swagger-ui/index.html` and OpenAPI JSON at `/v3/api-docs`. Both are public in the security configuration for local development.
- The admin production build passes; the backend compiles and starts successfully.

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
- JWT interceptor and API-driven pending-orders table with status badges, page-size selection, and server-side pagination in the admin dashboard.
- Guarded admin order-details page with an API-driven order header and item lines.
- Staff endpoint for full order details.
- Staff task-completion endpoint that completes the current Camunda user task and mirrors the next status into the database.
- Admin order-details Accept/Reject actions call the task-completion endpoint and replace the displayed order with the updated response.
- Swagger UI and OpenAPI documentation.
- English/Arabic translations with RTL support in both front-end apps.
- BPMN order process with an automatic validation worker.
- Automatic seeding for roles and order statuses.

### Partially Implemented

| Area | Current State |
|---|---|
| Admin Pending Orders | Table, status badges, page size, and pagination use live API data; stats, filter chips, search, and Accept/Reject actions are still static |
| Admin Order Details | Header and item lines use the API; customer, payment, timeline, metadata, and totals are static; Accept/Reject call the task endpoint, but loading/error states and per-status action labels are missing |
| Admin API Integration | Staff login, JWT interceptor, pending-orders, order-details, and task-completion requests are implemented; shared loading and error UI is pending |
| Order Workflow | Process starts, auto-validation works, and the backend task-completion API handles kitchen review, payment, preparation, and delivery; order-details Accept/Reject buttons call it, but preparation/delivery need dedicated actions |
| Order Service | `getOrderById` and task completion are implemented; get-by-process-key, update totals, cancel, and delete remain `TODO` |
| Contact Page | UI only; the form does not submit to the backend |
| Demo Data | No complete seed for products, categories, chefs, or staff users |
| Automated Tests | Specs exist but are minimal; several generated specs still need DI providers such as `HttpClientTestingModule` and `RouterTestingModule` |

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
- springdoc-openapi `3.1.1` (Swagger UI / OpenAPI)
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
- Protects `/pending-orders` and `/order-details/:id` with `AuthGuard`.
- Prevents logged-in staff from visiting the login page using `LoginGuard`.
- `AuthInterceptor` attaches the JWT and `Accept-Language` to admin API requests.
- `OrderService` calls `GET /orders/pending-orders`, `GET /orders/order-details/{id}`, and `POST /orders/complete-task/{orderId}`.
- Pending Orders page:
  - Live table with order reference, customer, date, quantity, total, and status.
  - Color-coded status badges from `StyleService`.
  - Page-size selector and server-side pagination backed by the API.
  - The View action navigates to `/order-details/:id`.
  - Stats, filter chips, search, and Accept/Reject buttons are still static.
- Order Details page:
  - Guarded route at `/order-details/:id`.
  - Order reference, status, creation date, item count, and item lines come from the API.
  - Customer, delivery, payment, timeline, order metadata, notes, and totals are still static placeholders.
  - Accept/Reject call `POST /orders/complete-task/{orderId}` and replace the order with the updated response. The same two buttons are reused for every status, and there is no loading/disabled state. Contact uses a static `tel:` link.
- English/Arabic translations and RTL support.
- Logout clears `sessionStorage` and redirects to `/login`.

#### Still Needed in the Admin Dashboard

- Add loading, error, and empty states, and render the stored `errorMessage` / `messageError`.
- Bind the stats, filter chips, search, and pending-orders action buttons to real data.
- Replace the remaining order-details placeholders with API data and calculated totals.
- Add per-status task actions: Mark paid, Mark ready, and Mark delivered, while keeping Accept/Reject only for steps that have a rejection branch.
- Disable action buttons while a request is in flight and show action-specific errors.

### Back-End

#### Authentication

- Customer sign-up and login.
- Staff login.
- BCrypt password hashing.
- JWT issuance.
- JWT filter on every request except `/auth/**`, `/v3/**`, and `/swagger-ui/**`.
- Unauthorized requests return `401`.

#### Data Management

- **Categories:** read, create, update, delete, bulk operations.
- **Products:** read, search, filter by category, create, update, delete, bulk operations.
- **Chefs:** read, create, update, delete.
- **Contacts:** read, create, delete.
- **Orders:** create, list customer orders, list pending orders based on staff role, fetch a single order with its items for staff, and complete the current workflow user task.

#### Security and Permissions

- Stateless JWT authentication.
- CORS allowed for:
  - `http://localhost:4200`
  - `http://localhost:6060`
- Method security enabled.
- `GET /orders/pending-orders`, `GET /orders/order-details/{id}`, and `POST /orders/complete-task/{orderId}` are available to:
  - `ADMIN`
  - `CASHIER`
  - `KITCHEN`
  - `DELIVERY`
- The task-completion endpoint additionally checks that the order's current status is one of the statuses assigned to the caller's role and only completes the matching workflow task.
- `/v3/**` and `/swagger-ui/**` are public for OpenAPI and Swagger UI.
- `/auth/**` is public; business endpoints require a bearer token.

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
8. Staff can complete Kitchen Review, Payment, Order Execution, and Delivery through `POST /orders/complete-task/{orderId}`.
9. Each completion updates the matching order status, including the kitchen and payment rejection paths.
10. The order-details page has Accept/Reject buttons wired to the endpoint; status-specific labels and loading states are still pending.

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
| Kitchen review | 🟡 API + UI wired | `POST /orders/complete-task/{orderId}` completes the task; Accept/Reject buttons call it, but labels/loading are generic |
| Payment | 🟡 API + UI wired | Same endpoint and buttons; Accept moves to `PREPARING`, Reject writes `REJECTED_PAYMENT` |
| Preparing | 🟡 API done | Same endpoint; completion moves the order to `OUT_FOR_DELIVERY`. The generic Accept button works, but a dedicated Mark ready action is pending |
| Out for delivery | 🟡 API done | Same endpoint; completion moves the order to `COMPLETED`. The generic Accept button works, but a dedicated Mark delivered action is pending |
| Completed | 🟡 API done | Status is written by the delivery completion path; admin feedback/loading state is pending |
| Rejection paths | 🟡 API done | Kitchen and payment decisions write `REJECTED_KITCHEN` / `REJECTED_PAYMENT`; preparation and delivery have no reject branch |
| Cancellation | ❌ Pending | `cancelOrder` is still a `TODO` |

> **Important:** The BPMN defines a `Submit Order` user task, but order creation currently starts the process just before automatic validation, so that task is skipped. Task completion is available through the backend API and the order-details Accept/Reject buttons, but per-status actions and loading states are still missing.

### What Remains for the Workflow

- Add dedicated per-status actions: Mark paid, Mark ready, and Mark delivered, keeping Accept/Reject only for steps with a rejection branch.
- Disable task action buttons while a request is in flight and show action-specific success/error feedback.
- Add an endpoint to change order status directly.
- Add an endpoint to cancel an order and cancel its Camunda process.
- Replace the hard-coded automatic approval with real validation.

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
│       ├── app/componants/      # Header / Footer / Login / Pending Orders / Order Details
│       ├── gaurd/               # Route guards
│       ├── interceptor/         # JWT + Accept-Language
│       ├── model/               # Order / Order Item / Order Status / Product / Category / Page models
│       ├── service/             # Auth, order, and status-style services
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

Current local configuration shape:

```yaml
spring:
  datasource:
    url: jdbc:oracle:thin:@//localhost:1521/orclpdb
    username: <your-db-username>
    password: <your-db-password>
```

Hibernate is configured with:

```yaml
jpa:
  hibernate:
    ddl-auto: update
```

Tables are created or updated automatically.

> Use your own local Oracle credentials. Do not commit real database passwords or the JWT secret; override them with environment variables or a local, untracked configuration.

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
| `GET` | `/orders/order-details/{id}` | Get one order with its items for staff |
| `POST` | `/orders/complete-task/{orderId}` | Complete the current workflow task and update the order status |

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

> Every business endpoint except `/auth/**`, `/v3/**`, and `/swagger-ui/**` requires `Authorization: Bearer <token>`.

---

## Known Limitations

- The admin pending-orders stats, filter chips, search, and Accept/Reject actions are still static; the table, page-size selector, and pagination use live data.
- The order-details page only binds the order header and item lines. Customer, delivery, payment, timeline, metadata, notes, and totals are still placeholders.
- Admin API errors are stored in `errorMessage` / `messageError` but are not rendered, and there are no loading or empty states.
- The order-details Accept/Reject buttons call the task endpoint, but the same two buttons are shown for every status. For `PREPARING` and `OUT_FOR_DELIVERY`, both buttons complete the task because those BPMN steps have no reject branch; dedicated Mark ready / Mark delivered actions are needed. The buttons also have no loading or disabled state.
- There is no action-specific success feedback, and the error handler reuses the order-details load message. The UI does not disable the buttons while a request is in flight, so repeated clicks can send duplicate requests.
- Some `OrderService` operations are still `TODO`:
  - `getOrderByProcessInstanceKey`
  - `updateTotals`
  - `cancelOrder`
  - `deleteOrder`
- The automatic validation worker always returns `APPROVE` and always sets the order status to `PENDING_KITCHEN_REVIEW`.
- The Camunda process starts before the create-order transaction commits, so the validation worker can race the order insert.
- Role restrictions for product, category, and chef CRUD are incomplete; any authenticated user can currently access them.
- There is no complete demo-data seed.
- The contact page is UI only.
- Automated test coverage is limited; generated specs are minimal and several still need DI providers such as `HttpClientTestingModule` and `RouterTestingModule`.

---

## Next Steps

1. Add loading, error, and empty states to the admin pages and render API errors.
2. Bind the pending-orders stats, filter chips, search, and Accept/Reject actions to real data.
3. Replace the remaining order-details placeholders with API data and calculated totals, then add the per-status action labels.
4. Move the Camunda process start to after the order transaction commits.
5. Add dedicated Mark paid / Mark ready / Mark delivered actions and disable buttons while a request is in flight.
6. Add action-specific success/error feedback and make repeated task submissions safe at the UI level.
7. Add a standalone endpoint for manual order status changes.
8. Complete the missing `OrderService` methods.
9. Add seed data for products, categories, chefs, and staff accounts.
10. Connect the contact page to the API.
11. Enforce role-based authorization for CRUD operations.
12. Fix the generated specs, add the missing DI providers, and add meaningful unit and integration tests.
13. Add optional Docker Compose support for Oracle and Camunda.

---

## Technical Notes

- The public API uses **1-based page numbers**; `RepoHelper` converts them to Spring's 0-based pages.
- The backend returns a `Page` with:
  - `content`
  - `totalElements`
  - `totalPages`
  - `number`
- The front-end adds `1` to `number` before displaying the current page.
- The JWT is stored in `sessionStorage` and attached by the `AuthInterceptor` in both Angular apps.
- Admin API calls send the JWT and `Accept-Language` through the admin `AuthInterceptor`.
- Backend error messages support English and Arabic through `Accept-Language`.
- Workflow task completion is backend-orchestrated: it looks up the open user task by `processInstanceKey` + `elementId`, completes it with the variables the BPMN gateways read, then updates `ORDERS.order_status_id`. Completing a task from Camunda Tasklist does not update the application database.
- The task endpoint accepts an optional `{ "decision": true | false }` body. The value is required for kitchen review and payment; preparation and delivery ignore it.
- CORS is currently limited to the local development origins.
- springdoc-openapi is pinned to `3.1.x` for Spring Boot 4.1 / Spring Data 4.1. The older 2.8.x line references the moved `org.springframework.data.util.TypeInformation` class and fails at startup.
- Swagger UI and `/v3/api-docs` are public for local development; restrict them before production.
- Database credentials and the JWT secret are local development values. Use environment variables or an untracked local configuration and never commit production secrets.

---

## Quick Links

| Service | URL |
|---|---|
| Customer App | http://localhost:4200 |
| Admin Dashboard | http://localhost:6060 |
| Back-End API | http://localhost:8085 |
| Swagger UI | http://localhost:8085/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8085/v3/api-docs |
| Camunda REST | http://localhost:8080 |
| Oracle DB | `localhost:1521/orclpdb` |

---

## Summary

The project has reached a working MVP for the customer journey, with a solid backend foundation and JWT security. The admin dashboard renders pending orders and order details from the API, and its Accept/Reject actions call the workflow task-completion endpoint. The backend can complete the Camunda kitchen, payment, preparation, and delivery tasks and mirror the result into the order status. The main focus now is per-status admin actions, loading/error feedback, the remaining order-details data, and the remaining service methods.
