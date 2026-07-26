
# 🥜 Families Nut Shop — Sales & Inventory Management System

A JavaFX + MySQL desktop application built for **Families Nut Shop** (Ramallah, Palestine) as the course project for **COMP333 — Database Systems** at Birzeit University.

The system manages the full retail lifecycle of a single-branch nut shop: supplier procurement, warehouse stock, product catalog, customer orders, payments, inventory auditing, and customer reviews — with both an **admin panel** and a **customer store interface**.

## ✨ Features

### Admin Panel (Employees — Admin role)
- 🔐 Secure login with SHA-256 hashed passwords
- 📊 Analytics dashboard: KPI cards, monthly revenue trend, customer growth, revenue by category, warehouse stock levels, employee performance
- 👤 Full CRUD management for Customers, Employees, Categories, Products, Suppliers, Orders, Payments, Purchases, Warehouses, Reviews, and Inventory Movements
- 🔎 Live search and filtering in every tab
- 🗑️ Soft-delete (disable) for Products, Suppliers, Categories, Warehouses to preserve history

### Customer Store
- 📝 Self-service account registration (validated, hashed passwords)
- 🛒 Browse in-stock products, add to cart, checkout with Cash/Card
- ⚡ **Atomic checkout transaction**: Order → OrderItems → stock decrement → Sale InventoryMovement → Payment (all-or-nothing with rollback)
- 📋 Personal order history
- ⭐ Product reviews — enforced one review per customer per product

## 🛠️ Tech Stack
- **Java 21+ / JavaFX** (FXML, controllers, charts)
- **MySQL 8** (mysql-connector-j 8.4.0)
- **Maven** build
- Pattern: Model → DAO → Controller → FXML per entity

## 🚀 Getting Started

### 1. Prerequisites
- JDK 21 or newer
- MySQL Server 8.x
- IntelliJ IDEA (recommended) or any Maven-capable IDE

### 2. Database Setup
Run these scripts in MySQL Workbench, in order:
```sql
-- 1. Creates the Nut_Shop schema, all 16 tables, and sample data
SOURCE nut_shop_fixed.sql;

-- 2. Adds customer accounts, hashed passwords, and the Online Store system employee
SOURCE customer_interface_migration.sql;
```

### 3. Configure the Connection
Edit `DataBaseConnection.java` if your credentials differ:
```java
URL  = "jdbc:mysql://localhost:3306/Nut_Shop"
USER = "root"
PASSWORD = "root1234"
```

### 4. Run
Open the project folder in IntelliJ (it detects `pom.xml` automatically), then run `HelloApplication.java`.

## 🔑 Test Accounts

| Role | Username | Password |
|---|---|---|
| Admin | `Lina` (first name) | `lina456` |
| Customer | any seeded customer email | `customer123` |
| New Customer | Create via **Create Customer Account** | your choice |

> Passwords are stored as SHA-256 hashes — the plaintext values above are hashed on login before comparison.

## 🗄️ Database Design
- **16 tables**, fully normalized to **3NF**
- Bridge tables: `OrderItems`, `PurchaseItems`, `WarehouseStock`, `SupplierProduct`, `SupplierPhone`
- `InventoryMovement` audit log with nullable `Purchase_ID` / `Order_ID` (Restock ← Purchase, Sale ← Order, Damage ← neither)
- 1-to-1 `Order`–`Payment` enforced by a UNIQUE constraint
- One-review-per-customer-per-product enforced at both DB and application level

See `report.pdf` for the full ERD, entity descriptions, relationships, normalization analysis, and the 20 documented queries.

## 📁 Project Structure
```
src/main/java/com/example/comp333project/
├── HelloApplication.java      # Entry point (opens login)
├── LoginController.java       # Dual admin/customer login
├── RegisterController.java    # Customer registration
├── Session.java               # Logged-in user state
├── SceneUtil.java             # Scene navigation
├── PasswordUtil.java          # SHA-256 hashing
├── DataBaseConnection.java    # MySQL connection
├── customer/  employee/  order/  payment/  warehouse/
├── category/  product/  supplier/  purchase/  review/
├── inventorymovement/  dashboard/  shop/
src/main/resources/com/example/comp333project/
└── *.fxml                     # One view per entity + login/register/shop/dashboard
```

## 👥 Authors
- **[Your Name]** — Customer, Employee, Order, Payment, Warehouse, Dashboard, Login, Shop
- **[Partner Name]** — Category, Product, Supplier, SupplierProduct, Review, Purchase, PurchaseItems, InventoryMovement

Birzeit University — COMP333 Database Systems
