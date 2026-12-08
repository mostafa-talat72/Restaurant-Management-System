# Restaurant Management System

نظام إدارة مطعم متكامل (Restaurant Management System) مبني كـ **Full-Stack Project**، بيغطي رحلة العميل من إنشاء الحساب وتصفح المنيو لحد إنشاء الطلب ومتابعته، وكمان لوحة منفصلة للموظفين والإدارة.

**Repository:** [mostafa-talat72/Restaurant-Management-System](https://github.com/mostafa-talat72/Restaurant-Management-System)

> **المرحلة الحالية:** MVP متقدم — تطبيق العميل شغّال End-to-End تقريبًا، ولوحة الإدارة وصلت لمرحلة تسجيل الدخول والحماية والتصميم، لكن ربط شاشة الطلبات وتنفيذ إجراءات الـ Workflow لسه قيد الاستكمال.

---

## 1. نظرة عامة

المشروع مقسوم لـ 3 تطبيقات مستقلة:

| التطبيق | الوصف | البورت |
|---|---|---|
| **Front-End** | تطبيق العملاء: تسجيل الدخول، المنيو، السلة، الطلبات، الشيفات | `4200` |
| **Admin Dashboard** | لوحة الموظفين: تسجيل الدخول، الطلبات المعلقة | `6060` |
| **Back-End** | REST API + قاعدة البيانات + Camunda Workflow | `8085` |

كل التطبيقات بتتكلم مع بعض عن طريق REST API، والمصادقة باستخدام **JWT**.

---

## 2. المرحلة الحالية

### اللي شغّال فعليًا

- تسجيل حساب جديد وتسجيل دخول للعملاء.
- إصدار JWT وحفظه في `sessionStorage`.
- حماية مسارات تطبيق العميل بـ `AuthGuard`.
- عرض المنتجات مع الأقسام والبحث والـ Pagination.
- إضافة المنتجات للسلة وتعديل الكميات وحذف العناصر.
- إنشاء طلب من السلة وتسجيله في قاعدة البيانات.
- عرض طلبات العميل الحالية وحالة كل طلب وتفاصيل عناصره.
- تسجيل دخول الموظفين من `admin-dashboard` عبر `/auth/login-staff`.
- حماية لوحة الإدارة بـ Guards.
- واجهة الطلبات المعلقة بتصميم كامل وبيانات تجريبية ثابتة.
- دعم **English / العربية** مع RTL في التطبيقين.
- BPMN Process لطلب المطعم مع Worker للتحقق التلقائي.
- Seeding تلقائي للأدوار وحالات الطلب.

### اللي لسه شغّال بشكل جزئي

| الجزء | الحالة الحالية |
|---|---|
| Admin Pending Orders | تصميم + بيانات ثابتة، مفيش API Call |
| Admin Logout | الزر موجود كشكل فقط في الهيدر |
| Admin API Integration | تسجيل الدخول شغّال، لكن مفيش Auth Interceptor لطلبات الـ API |
| Order Workflow | الـ Process بيبدأ، والتحقق التلقائي شغّال، لكن إكمال مهام الكاشير/المطبخ/الدليفري مش متاح من API |
| Order Service | بعض العمليات لسه `TODO` مثل الإلغاء والحذف والبحث بالـ ID |
| Contact Page | الصفحة تصميم فقط، والفورم مش بيبعت للباك إند |
| Demo Data | مفيش Seed كامل للمنتجات/الأقسام/الشيفات/حسابات الموظفين |
| Tests | التغطية الآلية محدودة جدًا |

---

## 3. المعمارية

```mermaid
flowchart LR
    C[Customer App<br/>Angular :4200] -->|REST + JWT| API[Spring Boot API :8085]
    A[Admin Dashboard<br/>Angular :6060] -->|Login + JWT| API
    API --> DB[(Oracle Database<br/>:1521)]
    API -->|Deploy / Start Process| CAM[Camunda 8<br/>REST :8080<br/>gRPC :26500]
    CAM -->|Job Worker| API
```

### تدفق الطلب باختصار

1. العميل بيضيف منتجات للسلة.
2. عند إنشاء الطلب، الباك إند بيحسب الإجماليات ويحفظ الطلب بحالة `CREATED`.
3. الباك إند بيبدأ Camunda Process ويحفظ `processInstanceKey` مع الطلب.
4. الـ `OrderValidationWorker` بيعمل تحقق تلقائي مبدئي، وحاليًا بيرجع `APPROVE` بشكل ثابت.
5. حالة الطلب بتتحدث لـ `PENDING_KITCHEN_REVIEW` والـ Process بيستنى مهمة المطبخ.
6. بعد كده المفروض يكمل: Kitchen Review → Payment → Preparing → Out for Delivery → Completed.

> **ملاحظة:** الخطوات اليدوية بعد المطبخ لسه محتاجة API + واجهة لإكمال المهام.

---

## 4. التقنيات المستخدمة

### Front-End / Admin Dashboard

- Angular `11.2.x`
- TypeScript `4.1.x`
- Bootstrap `4.6`
- `@ng-bootstrap/ng-bootstrap` `9.1.x`
- `@ngx-translate/core` للترجمة
- `ngx-cookie-service`
- Font Awesome
- Jasmine / Karma

### Back-End

- Java `17`
- Spring Boot `4.1.2`
- Spring Web MVC
- Spring Data JPA
- Spring Security
- JWT (`jjwt 0.12.6`)
- Bean Validation
- MapStruct `1.5.2`
- Lombok
- Oracle JDBC (`ojdbc17`)
- Camunda 8 (`camunda-spring-boot-3-starter 8.10.0`)
- Maven Wrapper

---

## 5. مميزات تطبيق العميل

### المصادقة

- `POST /auth/signup` لإنشاء حساب عميل.
- `POST /auth/login` لتسجيل الدخول.
- بعد النجاح بيتم حفظ:
  - `username`
  - `token`
  - `roles`
- كل الطلبات بعد كده بتتبعت ومعاها `Authorization: Bearer <token>`.
- `Accept-Language` بيتبعت مع كل Request لدعم رسائل الباك إند بالعربي والإنجليزي.

### المنتجات والمنيو

- عرض المنتجات مع الصور والأسعار.
- فلترة حسب القسم.
- بحث بالاسم أو الوصف.
- Pagination مع اختيار عدد المنتجات في الصفحة.
- إضافة المنتج للسلة.

### السلة والطلب

- عرض عناصر السلة.
- زيادة/تقليل الكمية.
- حذف عنصر.
- حساب إجمالي الكمية والسعر.
- إنشاء الطلب.
- صفحة نتيجة الطلب (نجاح/فشل).

### طلباتي

- عرض طلبات العميل فقط.
- عرض رقم الطلب والتاريخ والكمية والإجمالي والحالة.
- عرض تفاصيل عناصر الطلب.
- Pagination.
- ألوان مختلفة لكل حالة.

### صفحات أخرى

- صفحة الشيفات (متوصلة بالباك إند).
- صفحة التواصل (تصميم فقط حاليًا).
- تبديل اللغة عربي/إنجليزي مع RTL.
- رابط لوحة التحكم بيظهر بعد تسجيل الدخول.

---

## 6. مميزات لوحة الإدارة

- صفحة Login مخصصة للموظفين.
- بتستخدم `POST /auth/login-staff`.
- الباك إند بيرفض أي حساب دوره `CUSTOMER`.
- حفظ التوكن وبيانات الموظف في `sessionStorage`.
- حماية `/pending-orders` بـ `AuthGuard`.
- منع الموظف المسجل من الرجوع لصفحة Login بـ `LoginGuard`.
- شاشة Pending Orders بتصميم كامل:
  - كروت الطلبات
  - حالات ملوّنة
  - بيانات العميل والوقت والإجمالي
- دعم عربي/إنجليزي و RTL.
- زر Logout في الهيدر موجود كشكل فقط، ولم يتم ربطه بالمنطق بعد.

### المطلوب استكماله في لوحة الإدارة

- ربط شاشة الطلبات بـ `GET /orders/pending-orders`.
- إضافة `AuthInterceptor` لإرسال التوكن مع طلبات لوحة الإدارة.
- تفعيل زر Logout.
- إضافة أزرار تغيير حالة الطلب.
- إضافة Pagination وRefresh وError Handling.
- عرض تفاصيل الطلب الكاملة.

---

## 7. مميزات الباك إند

### المصادقة

- تسجيل مستخدم جديد.
- تسجيل دخول العملاء.
- تسجيل دخول الموظفين.
- تشفير الباسورد باستخدام BCrypt.
- إصدار JWT.
- فلتر JWT على كل الطلبات ما عدا `/auth/**`.
- منع الوصول بدون توكن صالح (401).

### إدارة البيانات

- **Categories:** قراءة، إضافة، تعديل، حذف، وإضافة/تعديل/حذف جماعي.
- **Products:** قراءة، بحث، فلترة بالقسم، إضافة، تعديل، حذف، وBulk Operations.
- **Chefs:** قراءة، إضافة، تعديل، حذف.
- **Contacts:** قراءة، إضافة، حذف.
- **Orders:** إنشاء، طلباتي، الطلبات المعلقة حسب دور الموظف.

### الأمان والصلاحيات

- JWT Stateless Authentication.
- CORS مسموح لـ:
  - `http://localhost:4200`
  - `http://localhost:6060`
- Method Security مفعّلة.
- `GET /orders/pending-orders` متاح لـ:
  - `ADMIN`
  - `CASHIER`
  - `KITCHEN`
  - `DELIVERY`

### الأدوار

| الدور | الصلاحية |
|---|---|
| `CUSTOMER` | يشوف طلباته فقط |
| `ADMIN` | يشوف كل حالات الطلبات |
| `CASHIER` | `PENDING_PAYMENT` و `REJECTED_PAYMENT` |
| `KITCHEN` | `PENDING_KITCHEN_REVIEW` و `PREPARING` و `REJECTED_KITCHEN` |
| `DELIVERY` | `OUT_FOR_DELIVERY` |

### حالات الطلب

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

## 8. دورة حياة الطلب و Camunda

ملف الـ BPMN موجود في:

```text
back-end/src/main/resources/bpmn/orderRequest.bpmn
```

اسم العملية:

```text
orderRequestProcessId
```

### المسار الأساسي

```text
Start Order
   ↓
Automatic Validation
   ↓
Kitchen Review
   ↓
Payment Order
   ↓
Order Execution
   ↓
Ready & Delivery
   ↓
Completed
```

### مسارات الرفض

- رفض تلقائي بعد التحقق.
- رفض من المطبخ.
- رفض من الكاشير.

### اللي متعمل فعليًا

- الـ BPMN بيتم deploy عند تشغيل الباك إند.
- إنشاء الطلب بيبدأ Process Instance.
- `OrderValidationWorker` شغّال.
- حالة الطلب بتتحدث لـ `PENDING_KITCHEN_REVIEW`.
- فيه `WorkFlowService` فيه:
  - `startProcess`
  - `completeTask`
  - `cancelProcess`

### اللي لسه ناقص

- Endpoint لإكمال مهام المستخدمين.
- Endpoint لتغيير حالة الطلب.
- Endpoint لإلغاء الطلب.
- ربط أزرار لوحة الإدارة بالـ Workflow.
- تحقق تلقائي حقيقي بدل `APPROVE` الثابت.

---

## 9. هيكل المشروع

```text
Restaurant Management System/
│
├── front-end/                   # تطبيق العملاء
│   └── src/
│       ├── app/componants/      # الصفحات والمكونات
│       ├── guard/               # Route Guards
│       ├── interceptor/         # JWT + Accept-Language
│       ├── model/               # Models
│       ├── service/             # API Services
│       └── assets/i18n/         # en.json / ar.json
│
├── admin-dashboard/             # لوحة الموظفين
│   └── src/
│       ├── app/componants/      # Header / Footer / Login / Pending Orders
│       ├── gaurd/               # Guards
│       ├── service/             # Auth Service
│       └── assets/i18n/         # en.json / ar.json
│
├── back-end/                    # Spring Boot API
│   └── src/main/
│       ├── java/.../
│       │   ├── config/          # Security, CORS, Seeders, Camunda Deployment
│       │   ├── controller/      # REST Controllers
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

## 10. تشغيل المشروع محليًا

### المتطلبات

- **Node.js + npm**
- **Java 17**
- **Oracle Database**
- **Camunda 8 Self-Managed**
- **Maven** (أو استخدام `mvnw` الموجود)

> سكربتات Angular مضبوطة مسبقًا على `NODE_OPTIONS=--openssl-legacy-provider` عشان تتوافق مع Node الحديث.

---

### 1) تجهيز قاعدة البيانات

عدّل بيانات الاتصال في:

```text
back-end/src/main/resources/application.yaml
```

الإعدادات الحالية:

```yaml
spring:
  datasource:
    url: jdbc:oracle:thin:@//localhost:1521/orclpdb
    username: EWALLET
    password: 123456
```

المشروع بيستخدم:

```yaml
jpa:
  hibernate:
    ddl-auto: update
```

يعني الجداول بتتcreate/update تلقائيًا.

> يفضل نقل بيانات الاتصال والـ JWT Secret إلى Environment Variables قبل الإنتاج.

---

### 2) تشغيل Camunda

المشروع متوقع Camunda 8 Self-Managed على:

- REST: `http://localhost:8080`
- gRPC: `http://localhost:26500`

شغّل Camunda قبل الباك إند عشان الـ BPMN Deployment والـ Worker يشتغلوا.

---

### 3) تشغيل الباك إند

```powershell
cd back-end
.\mvnw.cmd spring-boot:run
```

أو على Linux/macOS:

```bash
cd back-end
./mvnw spring-boot:run
```

الـ API هتشتغل على:

```text
http://localhost:8085
```

---

### 4) تشغيل تطبيق العميل

```powershell
cd front-end
npm install
npm start
```

هيفتح على:

```text
http://localhost:4200
```

---

### 5) تشغيل لوحة الإدارة

```powershell
cd admin-dashboard
npm install
npm start
```

هتشتغل على:

```text
http://localhost:6060
```

---

### 6) Build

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

## 11. البيانات الأولية (Seed Data)

يتم إنشاء البيانات التالية تلقائيًا عند تشغيل الباك إند:

- الأدوار:
  - `ADMIN`
  - `CUSTOMER`
  - `CASHIER`
  - `KITCHEN`
  - `DELIVERY`
- حالات الطلب.
- ربط كل دور بالحالات المسموح له بيها.

### غير متوفر تلقائيًا

- منتجات.
- أقسام.
- شيفات.
- حسابات موظفين جاهزة.

### إنشاء حساب موظف للتجربة

1. اعمل Signup عادي من التطبيق → هيتعمل بدور `CUSTOMER`.
2. غيّر دوره في قاعدة البيانات لـ `ADMIN` أو `CASHIER` أو `KITCHEN` أو `DELIVERY`.
3. سجّل دخول من لوحة الإدارة على:

```text
http://localhost:6060/login
```

> تسجيل الدخول من لوحة الإدارة بيرفض حساب `CUSTOMER`.

---

## 12. أهم الـ API Endpoints

### Auth

| Method | Endpoint | الوصف |
|---|---|---|
| `POST` | `/auth/signup` | إنشاء حساب عميل |
| `POST` | `/auth/login` | تسجيل دخول عميل |
| `POST` | `/auth/login-staff` | تسجيل دخول موظف |

### Products

| Method | Endpoint | الوصف |
|---|---|---|
| `GET` | `/products?page=1&size=10` | كل المنتجات |
| `GET` | `/products/{id}` | منتج واحد |
| `GET` | `/products/category/{categoryId}` | منتجات قسم |
| `GET` | `/products/search?key=...` | بحث |
| `POST` | `/products` | إضافة منتج |
| `PUT` | `/products` | تعديل منتج |
| `DELETE` | `/products?id=...` | حذف منتج |

### Categories

| Method | Endpoint | الوصف |
|---|---|---|
| `GET` | `/categories` | كل الأقسام |
| `GET` | `/categories/{id}` | قسم واحد |
| `POST` | `/categories` | إضافة قسم |
| `PUT` | `/categories` | تعديل قسم |
| `DELETE` | `/categories?id=...` | حذف قسم |

### Orders

| Method | Endpoint | الوصف |
|---|---|---|
| `POST` | `/orders` | إنشاء طلب |
| `GET` | `/orders/my-orders` | طلبات المستخدم الحالي |
| `GET` | `/orders/pending-orders` | الطلبات المعلقة للموظفين |

### Chefs / Contacts

| Method | Endpoint | الوصف |
|---|---|---|
| `GET` | `/chefs` | كل الشيفات |
| `POST` | `/chefs` | إضافة شيف |
| `PUT` | `/chefs` | تعديل شيف |
| `DELETE` | `/chefs?id=...` | حذف شيف |
| `GET` | `/contacts` | كل بيانات التواصل |
| `POST` | `/contacts` | إضافة بيانات تواصل |
| `DELETE` | `/contacts?id=...` | حذف بيانات تواصل |

> كل الـ Endpoints ما عدا `/auth/**` محتاجة `Authorization: Bearer <token>`.

---

## 13. القيود الحالية

- لوحة الإدارة لسه مش بتجيب الطلبات من الـ API.
- مفيش Auth Interceptor في لوحة الإدارة.
- زر Logout في لوحة الإدارة لسه شكلي.
- مفيش واجهة أو API لإكمال مهام الـ Workflow.
- بعض عمليات `OrderService` لسه `TODO`:
  - `getOrdersByStatus`
  - `getOrderById`
  - `getOrderByProcessInstanceKey`
  - `updateTotals`
  - `cancelOrder`
  - `deleteOrder`
- التحقق التلقائي في الـ Worker بيرجع `APPROVE` ثابت.
- صلاحيات الأدوار على CRUD الخاصة بالمنتجات والأقسام والشيفات لسه مش مقيّدة بالكامل؛ أي مستخدم مسجل يقدر يوصلها حاليًا.
- مفيش Seed كامل لبيانات تجريبية.
- صفحة التواصل تصميم فقط.
- التغطية الاختبارية محدودة.

---

## 14. الخطوات القادمة

1. ربط لوحة الإدارة بـ `GET /orders/pending-orders`.
2. إضافة `AuthInterceptor` في `admin-dashboard`.
3. تفعيل Logout ومسح الجلسة.
4. إضافة Endpoints لإكمال مهام Camunda وتغيير حالة الطلب.
5. إضافة أزرار Kitchen / Payment / Delivery في لوحة الإدارة.
6. استكمال عمليات `OrderService` الناقصة.
7. إضافة Seeder لبيانات تجريبية وحسابات موظفين.
8. ربط صفحة التواصل بالـ API.
9. تقييد عمليات CRUD حسب الدور.
10. إضافة اختبارات Unit/Integration مناسبة.
11. تجهيز Docker Compose اختياري لـ Oracle وCamunda.

---

## 15. ملاحظات تقنية

- الـ API بيستخدم **Page Number يبدأ من 1**، و`RepoHelper` بيحوّله لـ Spring Page يبدأ من 0.
- الباك إند بيرجع `Page` فيها:
  - `content`
  - `totalElements`
  - `totalPages`
  - `number`
- الواجهة بتضيف `1` على `number` عشان تعرض الصفحة بشكل صحيح.
- الـ JWT متخزن في `sessionStorage`، وبيتبعت عن طريق Interceptor.
- رسائل الأخطاء في الباك إند مدعومة بالعربي والإنجليزي عن طريق `Accept-Language`.
- الـ CORS مقتصر حاليًا على بيئة التطوير المحلية.
- الـ JWT Secret وبيانات قاعدة البيانات في `application.yaml` مخصصين للتطوير فقط.

---

## 16. روابط سريعة

| الخدمة | الرابط |
|---|---|
| Customer App | http://localhost:4200 |
| Admin Dashboard | http://localhost:6060 |
| Back-End API | http://localhost:8085 |
| Camunda REST | http://localhost:8080 |
| Oracle DB | `localhost:1521/orclpdb` |

---

## الخلاصة

المشروع وصل لمرحلة **MVP قابلة للتشغيل** من ناحية رحلة العميل، مع أساس قوي للباك إند والـ Workflow. التركيز الفترة القادمة المفروض يكون على **استكمال لوحة الإدارة** وربطها بالـ API، وتفعيل خطوات الـ Camunda User Tasks، واستكمال عمليات الطلبات الناقصة.
