# Families Nut Shop — Sales & Inventory Management System (JavaFX Desktop Application)

A desktop Sales & Inventory Management System built with JavaFX and MySQL for **Families Nut Shop**, a nut, chocolate, and gift shop in Ramallah, Palestine. The system provides a single-branch retail platform covering supplier procurement, multi-warehouse inventory, customer orders and payments, staff/product/warehouse administration, and a customer-facing storefront with reviews.

Key deliverables included with this repo:

- **Source code**: `src/` (Maven project)
- **Database schema & seed**: `database/1231192_1230918F.sql`
- **Project report + ERD**: `docs/DataBaseFinal.pdf`

## Features (complete list)

**Authentication & Accounts**
- Employee (Admin) login and Customer registration/login from a single login screen.
- Role-restricted admin access — only employees with the Admin role may sign in to the management panel.
- SHA-256 hashed password storage for both employees and customers.
- Session object holding the currently logged-in employee or customer.

**Catalog & Product Management**
- Product catalog organized by Category (Nuts, Chocolates, Gifts, Occasions).
- Product CRUD with soft-delete (disable) instead of permanent deletion.
- Real-time `CurrentStock` kept in sync with every inventory movement.
- Product reviews and star ratings, one review per customer per product (enforced at both DB and application level).

**Orders, Cart & Transactions**
- Admin-side Order management (create/update/cancel, linked to Customer and processing Employee).
- Customer-side shopping cart: browse in-stock products, add/remove items, adjust quantity.
- Order items stored in a dedicated junction table (`OrderItems`) preserving quantity and price at time of sale.
- Order history view for customers and staff.

**Payments**
- Cash and Card payment methods (`ENUM`).
- One-to-one Order–Payment relationship enforced by a UNIQUE constraint.
- Automatic transaction timestamping on payment insert.

**Inventory & Warehouses**
- `WarehouseStock` bridge table mapping Product ↔ Warehouse with per-location quantity.
- Warehouse capacity tracking, independent of per-product stock quantity.
- `InventoryMovement` audit log recording every Sale, Restock, and Damage event with employee, warehouse, and (nullable) purchase/order references.

**Procurement**
- Supplier management with multiple phone numbers per supplier (`SupplierPhone`).
- Purchase orders linked to Supplier and the Employee who placed them.
- `PurchaseItems` and `SupplierProduct` junction tables for per-line cost and per-supplier pricing.

**Staff & Admin Features**
- Employee account management with role assignment (Admin, Manager, Cashier, Stock Staff, Sales Employee).
- Analytics dashboard: KPI cards, monthly revenue trend, customer growth, revenue by category, warehouse stock levels, employee performance — all backed by live SQL queries and background-threaded loading.

**Customer Features**
- Self-service account registration with validation (email format, password length, confirm match, duplicate email check).
- Browse catalog, add to cart, checkout with Cash/Card.
- Personal order history and product review submission.

**Security & Data Integrity**
- SHA-256 password hashing (`PasswordUtil`) for employees and customers.
- SQL injection protection via `PreparedStatement` parameterized queries throughout every DAO.
- Session management with a per-user session object (`Session`).
- Soft-deletes / `Disabled_*` flags instead of hard deletes for Products, Suppliers, Categories, and Warehouses (data retention).
- Checkout implemented as a single atomic database transaction (Order → OrderItems → stock decrement → InventoryMovement → Payment), committing or rolling back as one unit.

**UX & Application Flow**
- JavaFX UI (FXML layouts) themed in a consistent red/gold palette.
- `SceneUtil` for scene navigation between login, register, main panel, and shop.
- Modular MVC-style controllers grouped by entity/feature folder.

## Architecture & Design

- **Language**: Java 21+, JavaFX (FXML-based UI).
- **Pattern**: MVC with a DAO layer per entity.
- **Notable modules**:
  - Entry point: `HelloApplication.java`
  - Controllers: `LoginController.java`, `RegisterController.java`, `HelloController.java`, plus one controller per entity (`CustomerController`, `EmployeeController`, `OrderController`, `PaymentController`, `WarehouseController`, `DashboardController`, `ShopController`, etc.)
  - DAO: one DAO class per entity (`CustomerDAO`, `EmployeeDAO`, `OrderDAO`, `PaymentDAO`, `ShopDAO`, `DashboardDAO`, ...)
  - Utilities: `DataBaseConnection.java`, `PasswordUtil.java`, `Session.java`, `SceneUtil.java`

**How it fits together:**
`HelloApplication` starts the app and loads `login.fxml`. `SceneUtil` swaps scenes and wires controllers. Controllers call DAO classes for DB operations through `DataBaseConnection`. Passwords are hashed with `PasswordUtil` before being stored or compared.

## Project structure (top-level, annotated)

```
NutShop/
├── src/
│   └── main/
│       ├── java/com/example/comp333project/
│       │   ├── HelloApplication.java        # Main application entry (opens login)
│       │   ├── HelloController.java         # Main panel top bar / logout
│       │   ├── LoginController.java         # Dual admin/customer login
│       │   ├── RegisterController.java      # Customer registration
│       │   ├── DataBaseConnection.java      # DB connection settings
│       │   ├── PasswordUtil.java            # SHA-256 hashing utility
│       │   ├── Session.java                 # Logged-in employee/customer session
│       │   ├── SceneUtil.java               # Scene navigation
│       │   ├── customer/  employee/  order/ # Entity packages (Model + DAO + Controller)
│       │   ├── payment/  warehouse/  product/
│       │   ├── category/  supplier/  purchase/
│       │   ├── review/  inventorymovement/
│       │   ├── dashboard/                   # Dashboard DAO + Controller
│       │   └── shop/                        # Customer store DAO + Controller
│       └── resources/com/example/comp333project/
│           └── *.fxml                       # One FXML view per entity + login/register/shop/dashboard/main
├── database/
│   └── 1231192_1230918F.sql                 # Schema, sample data, customer passwords, hashed employee passwords, system employee
├── docs/
│   └── DataBaseFinal.pdf                    # Project report, ERD, normalization, queries
├── pom.xml                                  # Maven build file
└── README.md                                # This file
```

## Requirements

- Java JDK 21 or newer
- JavaFX SDK 21+ (or the JavaFX runtime bundled with your JDK distribution)
- MySQL Server 8.0+
- Maven (bundled via IntelliJ, or standalone)

## Quick start — Run from source (IntelliJ)

1. Prepare the database (see next section).
2. Update DB credentials in `src/main/java/com/example/comp333project/DataBaseConnection.java` if they differ from the defaults.
3. Open the project folder in IntelliJ — it detects `pom.xml` automatically and downloads dependencies.
4. Run `HelloApplication.java`.

Alternate (build & run from terminal with Maven):
```
mvn clean javafx:run
```

## Database setup

Start MySQL and run the schema:

```sql
-- from terminal or MySQL client
mysql -u root -p

CREATE DATABASE Nut_Shop;
USE Nut_Shop;

-- In the repo:
SOURCE database/1231192_1230918F.sql;
```

DB connection is configured in: `src/main/java/com/example/comp333project/DataBaseConnection.java`

By default (example in repo):
```java
private static final String URL = "jdbc:mysql://localhost:3306/Nut_Shop?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
private static final String USER = "root";
private static final String PASSWORD = "root1234";
```
Change `USER` and `PASSWORD` to match your environment.

## Default test accounts

Use these to sign in and explore features quickly:

**Admin**
- First name: `Lina`
- Password: `lina456`

**Customer**
- Email: any seeded customer email in `Customer` table
- Password: `customer123`

**New Customer**
- Use **Create Customer Account** on the login screen to register your own.

(Passwords are stored as SHA-256 hashes — the plaintext values above are hashed on login before comparison.)

## How to exercise core features (short guide)

- **Login**: launch the app and log in as Admin (management panel) or Customer (storefront).
- **Admin — Browse & Manage**: open any tab (Customers, Products, Orders, Suppliers, Warehouses, ...) to view, search, insert, update, or delete records.
- **Admin — Dashboard**: view KPI cards and charts summarizing revenue, customer growth, stock levels, and employee performance.
- **Customer — Shop & Checkout**: browse in-stock products, add to cart, choose Cash or Card, and check out — this creates the order, decrements stock, logs an inventory movement, and records the payment in one transaction.
- **Customer — Reviews**: select a product and submit a rating and comment; a second review for the same product is rejected.
- **Customer — Order History**: view all past orders and their payment status.

## Security notes

- **Passwords**: hashed with SHA-256 before storage via `PasswordUtil`.
- **Session**: `Session.java` maintains the logged-in employee or customer while the app runs.
- **DB safety**: every DAO uses parameterized `PreparedStatement` queries to prevent SQL injection.
- **Role enforcement**: only employees with the Admin role can authenticate into the management panel.
- **Data retention**: Product, Supplier, Category, and Warehouse deletions use `Disabled_*` flags (soft deletes) instead of hard deletes.
- **Transactional integrity**: customer checkout runs as a single database transaction with rollback on failure, keeping `Product.CurrentStock`, `WarehouseStock`, and `InventoryMovement` consistent.

## Extending the application

Ideas and entry points for extension:
- Add a REST API layer wrapping the DAO classes for a web/mobile front-end.
- Add an online payment gateway integration in the Payment module.
- Add barcode scanning for the Product/Inventory modules.
- Support multiple branches/stores instead of a single-branch model.
- Externalize DB credentials via environment variables/config file.

Development pointers:
- Add controllers under `src/main/java/com/example/comp333project/` in the relevant entity package.
- Use a DAO class for any DB interaction and follow the existing `PreparedStatement` pattern.

## Documentation & artifacts

- Database schema, sample data, and customer-interface migration: `database/1231192_1230918F.sql`
- Project report, ER diagram, normalization analysis, and 20 documented queries: `docs/DataBaseFinal.pdf`

## Authors, acknowledgments & license

- Students: **Amir AbdelJabbar**, **Ramzi Hinawi**
- Client: Families Nut Shop, Ramallah, Rukab Street — Owner: Khaled Hinnawi
- Course: COMP333 — Database Systems, Birzeit University

This project was developed for academic purposes. © 2026 Amir AbdelJabbar & Ramzi Hinawi. All rights reserved.

## Contact

For questions about the project or to request permission to reuse parts of the code, open an issue in this repository.
