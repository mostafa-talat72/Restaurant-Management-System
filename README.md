# Restaurant Management System

A full-stack restaurant management system built as a final project. It covers the customer journey from sign-up and menu browsing to placing and tracking an order, plus a separate dashboard for staff and administrators.

**Repository:** [mostafa-talat72/Restaurant-Management-System](https://github.com/mostafa-talat72/Restaurant-Management-System)

> **Current stage:** Advanced MVP. The customer app works end-to-end, the admin dashboard has a working staff login, protected routes, an API-driven pending-orders list, status-aware task actions on the pending-orders and order-details pages, and management pages for products, categories, and users with multilingual (per-language tab) form fields. Content is stored bilingually (English/Arabic JSON per field) with product availability statuses (`ACTIVE`/`INACTIVE`) and automatic seed data on startup. The backend can complete the Camunda user tasks; the management form TypeScript wiring (loading form DTOs, switching/adding/removing language tabs, submitting, delete confirmation handling) is still being completed.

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

### Latest Update (2026-12-23)

- Product form endpoints: `GET /products/update/{id}` returns the bilingual `ProductFormDTO` for edit forms, and product write endpoints (`POST`/`PUT /products`, including bulk) now return `ProductFormDTO` as well. Read endpoints still return the single-language `ProductDTO` resolved from `Accept-Language`.
- Product status lookup API: `GET /product-status` and `GET /product-status/{id}` return the seeded `ACTIVE`/`INACTIVE` rows with names in the request language (404 with a localized message for unknown ids).
- Admin product form: the localized name/description fields are now dynamic per-language tabs driven by the supported-languages service and per-field selected-language sets (add via the remaining-languages modal, remove via the in-tab close button), the category dropdown is bound to the loaded categories, the status dropdown shape is in place (its TypeScript load/bind is the remaining wiring), and the image preview fills its box. Product create/update from the form now posts `ProductRequest`/`ProductUpdate` bodies (update extends request with `id`) through `ProductService`.
- Products list: a search button beside the search box and a delete-confirmation modal on the row delete actions (shape implemented; pending-product wiring in TypeScript per the form work above).

### Latest Update (2026-12-26)

- Redis caching across services: read DTOs are cached in Redis with the request language in every key (so a language switch never serves the other language's names), and writes evict the whole cache of their entity. Cached caches: `products` (paged lists, by category, search, single/form/entity reads), `orders` (pending/my orders, single order, by process key, status updates), `categories`, `chefs`, `contactInfos`, `orderItems`, `orderStatuses`, `productStatuses`, `roles`, `users` (list/by id/by username), and `userDetails`.
- `Page` → `PageDto` everywhere: every paged endpoint (products, products-by-category, search, my-orders, pending-orders) now returns a plain cache-friendly `PageDto` with the same JSON fields (`content`, `totalElements`, `totalPages`, `number`, `size`, `first`, `last`). Spring's `PageImpl` cannot be deserialized from Redis JSON, which is what broke caching at first.
- Product status is now **required**: `@NotNull` on `Product.status` and on `ProductRequestDTO.statusId` (message `product.status.required`, en/ar), with the same check mirrored in the admin product form. The backend resolves `statusId` at save/update time (unknown id → localized 404); the DB column stays nullable.
- Admins language handling now mirrors the customer app exactly: a root `LanguageService` owns `addLangs`/`setDefaultLang`, an `APP_INITIALIZER` load, and an `onLangChange` listener that syncs `<html lang/dir>`, the body `lang-ar` class, and the page title. Switching language updates the whole dashboard live (no reload); the old free-function helpers were removed.
- Product form save button shows the same loading spinner/`Saving...` state as the login button, and the product form/list guard against null data (safe navigation, null-coalesced error messages, defaulted model).

### Update (2026-12-24)

- Admin error/empty states: professional state cards (customer-app style — icon disc with badge, title, text, pill action) were added across the pending-orders, products, categories, and users lists and the product/category/user forms. The empty card sits **outside** the table panel as a standalone card below it. Shapes are always rendered for now; the components own when each appears (pending-orders and products lists are bound to their live data, categories/users shapes are ready for their API wiring).
- Product form wiring: the status dropdown is loaded from `GET /product-status` via the new frontend `ProductStatusService` and bound to `selectedStatusId`; the form now initializes its product model safely (no undefined-product rendering errors), builds the create/update payloads from the form (flat `categoryId`/`statusId`), and dispatches save vs update from the route (`isNewProduct`).
- Products list API errors are surfaced through an `errorMessage` state instead of console-only logging.

### Update (2026-12-21)

- Multilingual content: localized fields (product/category/chef names and descriptions, contact subject/message, order status, role, and user profile name/address) are stored as JSON text (`{"en":"...","ar":"..."}`) in existing `VARCHAR2` columns via `LanguageConverter`, validated by `@ValidLanguages` (supported keys `ar`/`en`; each field may carry one, both, or later more languages). Response DTOs expose a single `String` in the request language (from `Accept-Language`, with en → ar fallback), while parallel `*FormDTO`s return the full language map for edit forms.
- Product availability: new `ProductStatus` lookup (`ACTIVE` / `INACTIVE`, bilingual names), linked from `Product` (`status_id`), exposed on product DTOs and accepted as `statusId` on product create/update payloads.
- JPA auditing on orders (`created_at`/`created_by`/`updated_at`/`updated_by`): the auditor is the authenticated username, or `system` for background workers without a security context.
- Seeders now live in `config.seeders` and run automatically on startup (idempotent, skip when rows exist): roles, order statuses (+ role mappings), test users for every role, user profiles, contact messages, categories, products (all seeded as `ACTIVE`), chefs, and product statuses — sourced from the bilingual SQL files in `final-project-911/sqlfiles`, which were converted to the same JSON shape (category lookups now use `JSON_VALUE(NAME, '$.en')`).
- Admin forms: product/category/user forms use per-language tabs (choose/add/remove languages freely — no language is mandatory beyond the backend rule that a required field carries at least one non-blank translation), an add-language modal listing only not-yet-added languages, a product image preview that fills its box, a delete-confirmation modal on the products list, and a search button beside the search box. Response field names in the admin TypeScript models for products are single-language strings matching the backend DTOs.

### Previous Update (2026-12-10)

- Added `POST /orders/complete-task/{orderId}`. It completes the open Camunda user task for the order's current status, passes the approval variable when the step needs one, and mirrors the next status into `ORDERS.order_status_id`.
- The task-completion flow handles `PENDING_KITCHEN_REVIEW`, `PENDING_PAYMENT`, `PREPARING`, and `OUT_FOR_DELIVERY`, including the kitchen and payment rejection paths.
- Added a shared `OrderAction` config in the admin dashboard so the pending-orders table and order-details page render the same status-aware task actions: Accept/Reject for kitchen review, Mark paid/Reject for payment, Mark ready for preparation, and Mark delivered for delivery. A decision is sent only for steps that have a reject branch.
- Fixed the order workflow switch to use the `OrderStatusCode` enum. Case labels cannot call `Enum.name()` because they must be compile-time constants.
- Added English and Arabic messages for missing processes, invalid task decisions, role/status mismatches, and unavailable tasks.
- Task buttons disable while their request is in flight, per-row submission state prevents duplicate requests in the pending-orders table, and action errors render inline on both staff pages. Success toasts and list loading/empty states are still pending.
- The admin pending-orders table now renders live data from `GET /orders/pending-orders`, including status badges, per-status task actions, a page-size selector, and server-side pagination. The View action opens a dedicated order-details page.
- Added a guarded `/order-details/:id` page. The order header and line items come from the new `GET /orders/order-details/{id}` endpoint; customer, payment, timeline, metadata, and totals remain static.
- Hardened the order-details template against missing data, fixed product image paths to resolve from the app's `assets` folder, and made admin API error handlers null-safe.
- Implemented `getOrderById` and restricted the staff order-details endpoint to `ADMIN`, `CASHIER`, `KITCHEN`, and `DELIVERY`.
- Added springdoc-openapi `3.1.1` with Swagger UI at `/swagger-ui/index.html` and OpenAPI JSON at `/v3/api-docs`. Both are public in the security configuration for local development.
- The admin production build passes; the backend compiles and starts successfully.

### Admin Management Mockups Completed (2026-12-10)

- Created UI-only list + form components for products, categories, and users, with static demo rows/cards and empty TS classes. The components follow the shared admin visual pattern: hero header/breadcrumb, section heading, toolbar with search/add button, table/cards, pagination, and action buttons.
- All six management routes added with `AuthGuard` protection: `/products`, `/products/new`, `/products/:id/edit`, `/categories`, `/categories/new`, `/categories/:id/edit`, `/users`, `/users/new`, `/users/:id/edit`.
- Management dropdown added to the admin header linking to products, categories, and users pages.
- English and Arabic translation keys added for all new pages, form labels, actions, and empty states.
- Shared admin CRUD styling added to `styles.css` and `rtl.css` (responsive, RTL-aware).
- Build passes cleanly; all changes remain uncommitted.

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
- Guarded admin management mockups for products, categories, and users, reachable from the header Management dropdown, with English/Arabic labels and RTL support.
- Staff endpoint for full order details.
- Staff task-completion endpoint that completes the current Camunda user task and mirrors the next status into the database.
- Admin pending-orders and order-details task actions are status-aware, call the task-completion endpoint, and refresh their order data from the response or a list reload.
- Swagger UI and OpenAPI documentation.
- English/Arabic translations with RTL support in both front-end apps.
- BPMN order process with an automatic validation worker.
- Bilingual content storage and validation: localized fields accept/send JSON objects (`{"en":"...","ar":"..."}`), one or both languages; display responses resolve a single language from `Accept-Language`.
- Automatic seeding on startup for roles, order statuses and their mappings, product statuses, test users (one per role) with profiles, contact messages, categories, products (seeded `ACTIVE`), and chefs.
- JPA auditing fields on orders (timestamps and creating/modifying usernames, `system` for background jobs).
- Admin error/empty state cards (customer-app style, empty card outside the table panel) on the pending-orders, products, categories, and users lists and the management forms.
- Admin language switching now mirrors the customer app (`LanguageService` with root injection, `onLangChange` document sync), so switching updates the whole dashboard live without a reload; the save button shows the login-style loading spinner while submitting.
- Product status lookup endpoints (`GET /product-status`, `GET /product-status/{id}`) with bilingual names resolved by `Accept-Language`; a status is required on product create/update (`@NotNull` on the model and on `ProductRequestDTO.statusId`).
- Redis caching on the read paths above (language-scoped keys, full eviction on writes), with paged endpoints returning the cache-friendly `PageDto` instead of Spring's `PageImpl`.
- Product edit-form endpoint (`GET /products/update/{id}`) returning both languages; product create/update responses also return the form DTO.

### Partially Implemented

| Area | Current State |
|---|---|
| Admin Pending Orders | Table, status badges, per-status task actions, page size, and pagination use live API data; stats, filter chips, and search are still static. Task buttons disable while submitting and action errors render inline. |
| Admin Order Details | Header, item lines, and per-status task actions use the API; buttons disable while submitting and errors render inline. Customer, payment, timeline, metadata, and totals are still static. |
| Admin Products / Categories / Users | List and add/edit pages exist with translated labels and per-language tabbed fields (add/remove-language modal, in-tab remove, image preview, delete-confirmation modal, search button, error/empty state cards), and are protected by `AuthGuard`. The product form loads/saves through the backend form endpoints and service methods; the categories/users lists are still static demos, and their state-card toggling plus the remaining tab/delete wiring in TypeScript is still in progress; the other entities' `*FormDTO` mapper methods are not yet exposed by endpoints. |
| Order Workflow | Process starts, auto-validation works, and the backend task-completion API handles kitchen review, payment, preparation, and delivery; both staff order views expose the matching per-status actions, while success feedback and edge-case hardening are pending. |
| Order Service | `getOrderById` and task completion are implemented; get-by-process-key, update totals, cancel, and delete remain `TODO` |
| Contact Page | UI only; the form does not submit to the backend |
| Demo Data | Backend seeders insert categories, products, chefs, test users with profiles, contact messages, and product statuses on an empty database; seeding is skipped once rows exist, so later manual edits are preserved. |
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
- Protects `/pending-orders`, `/order-details/:id`, and the product, category, and user management routes with `AuthGuard`.
- Prevents logged-in staff from visiting the login page using `LoginGuard`.
- `AuthInterceptor` attaches the JWT and `Accept-Language` to admin API requests.
- `OrderService` calls `GET /orders/pending-orders`, `GET /orders/order-details/{id}`, and `POST /orders/complete-task/{orderId}`.
- Header Management dropdown links to the products, categories, and users pages.
- Pending Orders page:
  - Live table with order reference, customer, date, quantity, total, and status.
  - Color-coded status badges from `StyleService`.
  - Page-size selector and server-side pagination backed by the API.
  - The View action navigates to `/order-details/:id`.
  - Each row renders only the task actions allowed for its status; task buttons disable while a task request is in flight.
  - Stats, filter chips, and search are still static.
- Order Details page:
  - Guarded route at `/order-details/:id`.
  - Order reference, status, creation date, item count, and item lines come from the API.
  - Customer, delivery, payment, timeline, order metadata, notes, and totals are still static placeholders.
  - Task actions are generated from a shared status-to-actions config: Accept/Reject for kitchen review, Mark paid/Reject for payment, Mark ready for preparation, and Mark delivered for delivery. Successful actions replace the order with the API response, buttons disable while a request is in flight, errors render inline, and statuses without a task show a no-actions message.
- Management pages:
  - Products: `/products` list with live API data (search box + search button, category filter, pagination via `ngb-pagination`, edit/delete actions with a delete-confirmation modal); `/products/new` and `/products/:id/edit` share an add/edit form with per-language tabbed name/description fields (add-language modal listing remaining languages, in-tab remove), category and status dropdowns, price, image path, and a filling image preview.
  - Categories: `/categories` list with badge icons, product counts, pagination, and edit/delete actions; `/categories/new` and `/categories/:id/edit` share a form with a per-language tabbed name field, badge label, logo icon, and icon preview.
  - Users: `/users` list with staff/customer rows, role badges, contact details, search/role filters, pagination, and edit/delete actions; `/users/new` and `/users/:id/edit` share a form split into account credentials and profile details, with per-language tabbed full-name and address fields.
  - All six pages are guarded, translated in English and Arabic, and use shared styles in `styles.css` and `rtl.css`. The localized tab behaviour (switching, add/remove via the modal, remove-language confirmation) and the remaining form submits are still being wired in TypeScript; the backend mapper methods for the form DTOs are ready but not yet exposed by endpoints.
- English/Arabic translations and RTL support.
- Logout clears `sessionStorage` and redirects to `/login`.

#### Still Needed in the Admin Dashboard

- Finish wiring the product, category, and user pages to the backend CRUD endpoints: load lists, add search/filter/pagination logic, load a record for edit (via the `*FormDTO` views), wire language tab switching/add/remove and the delete confirmation, validate and submit the forms.
- Add loading and empty states; action errors now render inline, but initial page loading and empty feedback are still missing.
- Bind the stats, filter chips, and search to real data.
- Replace the remaining order-details placeholders with API data and calculated totals.
- Add success feedback after task completion and cover the status-to-actions mapping with unit tests.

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
- **Products:** read, search, filter by category, create, update, delete, bulk operations; each product carries an availability status (`ACTIVE`/`INACTIVE`) accepted as `statusId` on create/update payloads.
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
10. The pending-orders and order-details pages render per-status task actions; preparation and delivery complete without a decision.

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
| Kitchen review | ✅ Done | `POST /orders/complete-task/{orderId}` completes the task; Accept and Reject render only for `PENDING_KITCHEN_REVIEW`, and buttons disable while submitting |
| Payment | ✅ Done | Mark paid and Reject render only for `PENDING_PAYMENT`; approval moves to `PREPARING`, rejection writes `REJECTED_PAYMENT` |
| Preparing | ✅ Done | Mark ready completes the task and moves the order to `OUT_FOR_DELIVERY` |
| Out for delivery | ✅ Done | Mark delivered completes the task and moves the order to `COMPLETED` |
| Completed | ✅ Done | Status is written by the delivery completion path; both staff pages show no task actions for it |
| Rejection paths | ✅ Done | Kitchen and payment decisions write `REJECTED_KITCHEN` / `REJECTED_PAYMENT`; preparation and delivery have no reject branch |
| Cancellation | ❌ Pending | `cancelOrder` is still a `TODO` |

> **Important:** The BPMN defines a `Submit Order` user task, but order creation currently starts the process just before automatic validation, so that task is skipped. Task completion is available through the backend API and status-aware actions on both staff pages; remaining work is success feedback and edge-case hardening.

### What Remains for the Workflow

- Add success feedback/toasts after task completion.
- Add loading and empty states to the staff order pages.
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

### Product Statuses

Product availability is also a seeded lookup table (no enum), referenced by code:

| Code | Meaning |
|---|---|
| `ACTIVE` | Product is available (all seeded products start with this status) |
| `INACTIVE` | Product is not available |

A status is required when creating a product (`@NotNull` on `ProductRequestDTO.statusId` and on the `Product` model); the database column itself stays nullable.

---

### Multilingual Content

Localized fields are stored as JSON text in the existing `VARCHAR2` columns and exposed as `Map<String, String>`:

- **Storage:** `LanguageConverter` converts the map to JSON text on write and back on read. Oracle 19c has no native JSON type, and Hibernate's `@JdbcTypeCode(SqlTypes.JSON)` maps to `BLOB` there — a `LOB` column cannot be unique and cannot be ordered or compared with `=`, which the menu name/search/sort features need. Storing JSON text keeps those queries working while responses still carry JSON objects.
- **Validation:** `@ValidLanguages` accepts only the supported keys (`ar`, `en`). A required field must carry at least one non-blank language; the choice of languages per record is free.
- **Responses:** the regular DTOs return one `String` in the request language (from `Accept-Language`, falling back to English then Arabic). The parallel `*FormDTO`s return the full language map for edit forms.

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
│       ├── app/componants/      # Header / Footer / Login / Pending Orders / Order Details / Products / Categories / Users + forms
│       ├── gaurd/               # Route guards
│       ├── interceptor/         # JWT + Accept-Language
│       ├── model/               # Order / Order Item / Order Status / Product / Category / Page models
│       ├── service/             # Auth, order, and status-style services
│       └── assets/i18n/         # en.json / ar.json
│
├── back-end/                    # Spring Boot API
│   └── src/main/
│       ├── java/.../
│       │   ├── annotation/      # @ValidLanguages
│       │   ├── auditing/        # Current-auditor provider for JPA auditing
│       │   ├── config/          # Security, CORS, Camunda deployment, JPA auditing, Redis cache
│       │   │   └── seeders/     # Startup seeders (idempotent, run on empty tables)
│       │   ├── controller/      # REST controllers
│       │   ├── converter/       # LanguageConverter (localized JSON columns)
│       │   ├── dto/             # Response DTOs (single-language) + *FormDTOs (all languages)
│       │   ├── exception/
│       │   ├── helper/
│       │   ├── mapper/
│       │   ├── model/
│       │   ├── repo/
│       │   ├── service/
│       │   └── validator/       # SupportedLanguagesValidator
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

The backend automatically seeds on startup (each seeder only inserts while its table is empty, so restarts and manual edits are safe):

- Roles: `ADMIN`, `CUSTOMER`, `CASHIER`, `KITCHEN`, `DELIVERY`.
- Order statuses and their role-to-order-status mappings.
- Product statuses: `ACTIVE`, `INACTIVE`.
- Categories and products (bilingual names/descriptions from the converted `final-project-911/sqlfiles` scripts; every seeded product starts `ACTIVE`).
- Chefs (bilingual name/specialty).
- Demo contact messages.
- User profiles for the test accounts below (bilingual name/address, age, phone).

### Seeded Test Accounts

One test account per role, created by `UserSeeder` (passwords are for local testing only and are stored BCrypt-hashed):

| Username | Password | Role |
|---|---|---|
| `test_admin` | `Admin123` | `ADMIN` |
| `test_cashier` | `Cashier123` | `CASHIER` |
| `test_kitchen` | `Kitchen123` | `KITCHEN` |
| `test_delivery` | `Delivery123` | `DELIVERY` |
| `test_customer` | `Customer123` | `CUSTOMER` |

Log in from:

```text
http://localhost:6060/login
```

> The staff login endpoint rejects accounts with the `CUSTOMER` role (`test_customer` uses the customer login instead).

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
| `GET` | `/products/update/{id}` | Get one product as form DTO (both languages, for edit forms) |
| `POST` | `/products` | Create a product |
| `PUT` | `/products` | Update a product |
| `DELETE` | `/products?id=...` | Delete a product |

> Localized fields (`name`, `description`, ...) are sent and stored as JSON objects in requests — one language or both: `"name": {"en": "Chicken Burger", "ar": "برجر دجاج"}`. Read responses return each localized field as a single string in the `Accept-Language` language; product write responses and the form endpoint return the full language map.

### Product Statuses

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/product-status` | List product statuses (`ACTIVE`, `INACTIVE`) |
| `GET` | `/product-status/{id}` | Get one product status |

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

- The admin pending-orders stats, filter chips, and search are still static; the table, per-status task actions, page-size selector, and pagination use live data.
- The order-details page only binds the order header, item lines, and task actions. Customer, delivery, payment, timeline, metadata, notes, and totals are still placeholders.
- Admin error/empty state cards are in place across the pending-orders, products, categories, and users lists and the management forms (empty card outside the table panel); their visibility toggling for the still-static categories/users lists is pending, and loading states are still missing.
- Task actions are status-aware and disable while a request is in flight, so repeated clicks cannot send duplicate requests. There is still no success feedback/toast after an action completes.
- Some `OrderService` operations are still `TODO`:
  - `getOrderByProcessInstanceKey`
  - `updateTotals`
  - `cancelOrder`
  - `deleteOrder`
- The automatic validation worker always returns `APPROVE` and always sets the order status to `PENDING_KITCHEN_REVIEW`.
- The Camunda process starts before the create-order transaction commits, so the validation worker can race the order insert.
- Role restrictions for product, category, and chef CRUD are incomplete; any authenticated user can currently access them.
- Demo seed data (categories, products, chefs, test users/profiles, contact messages, statuses) is inserted by backend seeders only while the tables are empty; the bilingual source scripts live outside this repo in `final-project-911/sqlfiles` and have been converted to the JSON shape.
- The contact page is UI only.
- Automated test coverage is limited; generated specs are minimal and several still need DI providers such as `HttpClientTestingModule` and `RouterTestingModule`.

---

## Next Steps

1. Add loading and empty states to the admin pages; action errors already render inline.
2. Bind the pending-orders stats, filter chips, and search to real data.
3. Replace the remaining order-details placeholders with API data and calculated totals.
4. Move the Camunda process start to after the order transaction commits.
5. Add success feedback after task completion and cover the status-to-actions mapping with unit tests.
6. Add a standalone endpoint for manual order status changes.
7. Complete the missing `OrderService` methods.
8. Expose the remaining `*FormDTO` views from endpoints (category/chef/contact/user) and finish the admin management form wiring (categories/users list data and state-card visibility toggles, remaining tab/delete behaviour).
9. Connect the contact page to the API.
10. Enforce role-based authorization for CRUD operations.
11. Fix the generated specs, add the missing DI providers, and add meaningful unit and integration tests.
12. Add optional Docker Compose support for Oracle and Camunda.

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
- Localized columns store JSON text (`{"en":"...","ar":"..."}`) in `VARCHAR2` via `LanguageConverter`.
- Redis caching (`spring.cache.type=redis`, JSON serializer, 10-minute default TTL): every cached key includes the request language so a switch never serves stale-language names; writes (`save`/`update`/`delete`, including bulk) evict their whole cache. Paged endpoints return `PageDto` instead of `PageImpl` because `PageImpl` has no Jackson creator and cannot be read back from a JSON cache. On Oracle 19c (no native JSON type) `@JdbcTypeCode(SqlTypes.JSON)` would map to `BLOB`, which cannot be unique, ordered, or compared with `=` — all needed by menu search/sort/duplicate checks. Response DTOs resolve one language per field from `Accept-Language` (fallback en → ar); `*FormDTO`s return the full map for edit forms.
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

The project has reached a working MVP for the customer journey, with a solid backend foundation and JWT security. The admin dashboard renders pending orders and order details from the API, and its status-aware task actions call the workflow task-completion endpoint. The backend can complete the Camunda kitchen, payment, preparation, and delivery tasks and mirror the result into the order status. The main focus now is success feedback, loading/empty states, the remaining order-details data, and the remaining service methods.
