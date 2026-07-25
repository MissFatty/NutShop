DROP DATABASE IF EXISTS Nut_Shop;
CREATE DATABASE Nut_Shop;
use Nut_Shop;
CREATE TABLE Customer (
Customer_ID INT AUTO_INCREMENT,
Customer_FName VARCHAR(128) NOT NULL,
Customer_SName VARCHAR(128) NOT NULL,
Customer_Email varchar(128) NOT NULL UNIQUE,
Customer_RegistrationDate DATE NOT NULL DEFAULT (CURRENT_DATE),
PRIMARY KEY (Customer_ID)
);
INSERT INTO Customer
(Customer_FName, Customer_SName, Customer_Email, Customer_RegistrationDate)
VALUES
('Ahmad',    'Khalil',      'ahmad.khalil@gmail.com',      '2024-03-15'),
('Lina',     'Mansour',     'lina.mansour@outlook.com',    '2024-05-22'),
('Omar',     'Hassan',      'omar.hassan@yahoo.com',       '2024-08-10'),
('Reem',     'Saleh',       'reem.saleh@gmail.com',        '2025-01-05'),
('Khaled',   'Daoud',       'kdaoud@hotmail.com',          '2025-04-18'),
('Sara',     'Awad',        'sara.awad@gmail.com',         '2024-02-08'),
('Mohammed', 'Najjar',      'm.najjar@outlook.com',        '2024-06-30'),
('Nour',     'Khoury',      'nour.khoury@yahoo.com',       '2024-07-14'),
('Mahmoud',  'Haddad',      'mahmoud.h@gmail.com',         '2024-09-21'),
('Salma',    'Abdallah',    'salma.abdallah@hotmail.com',  '2024-11-03'),
('Hassan',   'Salah',       'hassan.salah@gmail.com',      '2024-12-12'),
('Rania',    'Sabbagh',     'rania.s@outlook.com',         '2025-02-19'),
('Yousef',   'Jaber',       'yousef.jaber@yahoo.com',      '2025-03-07'),
('Mariam',   'Issa',        'mariam.issa@gmail.com',       '2025-05-25'),
('Ibrahim',  'Sweidan',     'ibrahim.sw@hotmail.com',      '2025-06-11'),
('Layla',    'Salman',      'layla.salman@gmail.com',      '2025-07-29'),
('Ali',      'Yassin',      'ali.yassin@outlook.com',      '2024-04-02'),
('Dina',     'Younis',      'dina.younis@yahoo.com',       '2024-10-16'),
('Mostafa',  'Zaidan',      'mostafa.z@gmail.com',         '2025-08-23'),
('Hala',     'Habash',      'hala.habash@hotmail.com',     '2025-09-09'),
('Tariq',    'Asfour',      'tariq.asfour@gmail.com',      '2024-01-20'),
('Fatima',   'Rashid',      'fatima.rashid@outlook.com',   '2025-10-04'),
('Sami',     'Khatib',      'sami.khatib@yahoo.com',       '2025-11-15'),
('Manal',    'Qasim',       'manal.qasim@gmail.com',       '2025-12-28'),
('Rami',     'Shawa',       'rami.shawa@hotmail.com',      '2026-01-08'),
('Yasmin',   'Barakat',     'yasmin.b@gmail.com',          '2024-03-29'),
('Bilal',    'Ghanem',      'bilal.ghanem@outlook.com',    '2024-08-26'),
('Aisha',    'Hammoudeh',   'aisha.h@yahoo.com',           '2025-01-31'),
('Wael',     'Hijazi',      'wael.hijazi@gmail.com',       '2025-04-12'),
('Rasha',    'Kanaan',      'rasha.kanaan@hotmail.com',    '2026-02-17'),
('Jamal',    'Mustafa',     'jamal.mustafa@gmail.com',     '2024-05-04'),
('Mona',     'Nasser',      'mona.nasser@outlook.com',     '2024-07-18'),
('Karim',    'Odeh',        'karim.odeh@yahoo.com',        '2025-03-26'),
('Suha',     'Qaisi',       'suha.qaisi@gmail.com',        '2025-08-08'),
('Nader',    'Sabri',       'nader.sabri@hotmail.com',     '2025-10-21'),
('Zeina',    'Shami',       'zeina.shami@gmail.com',       '2026-03-02'),
('Ziad',     'Tannous',     'ziad.tannous@outlook.com',    '2024-09-13'),
('Hanan',    'Yousef',      'hanan.y@yahoo.com',           '2025-02-06'),
('Adel',     'Zayyad',      'adel.zayyad@gmail.com',       '2025-06-22'),
('Farah',    'Touqan',      'farah.touqan@hotmail.com',    '2026-04-14');

SELECT * 
FROM Customer;

CREATE TABLE Employee (
Employee_ID INT AUTO_INCREMENT,
Employee_FName VARCHAR(128) NOT NULL,
Employee_SName VARCHAR(128) NOT NULL,
Employee_Phone VARCHAR(20),
Employee_Password VARCHAR(255) NOT NULL,
Employee_Role VARCHAR(128) NOT NULL,
Employee_Salary DECIMAL(10,1) NOT NULL,
Employee_HireDate DATE NOT NULL,
PRIMARY KEY (Employee_ID)
);

INSERT INTO Employee
(Employee_FName, Employee_SName, Employee_Phone, Employee_Password,
 Employee_Role, Employee_Salary, Employee_HireDate)
VALUES
('Ameer',  'Khaled',   '+970-59-111-1111', 'pass123',   'Manager',         4500.0, '2023-01-15'),
('Sara',   'Ahmad',    '+970-59-222-2222', 'sara2024',  'Cashier',         2200.5, '2024-03-10'),
('Omar',   'Yousef',   '+970-59-333-3333', 'omar789',   'Stock Staff',     2500.0, '2022-11-05'),
('Lina',   'Hassan',   '+970-59-444-4444', 'lina456',   'Cashier',         4000.0, '2021-07-20'),
('Bassem', 'Sayrafi',  '+970-59-555-5555', 'root1234',  'Admin',           5000.0, '2021-07-20'),
('Majd',   'Ali',      '+970-59-666-6666', 'majd321',   'Sales Employee', 2800.5, '2025-02-01');
DROP TABLE Employee;
SHOW DATABASES;

 
CREATE TABLE Category (
    Category_ID INT AUTO_INCREMENT,
    Category_Name VARCHAR(128) NOT NULL,
    Description VARCHAR(255),
    Disabled_Category BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (Category_ID)
);
 
INSERT INTO Category (Category_Name, Description) VALUES
('Nuts',       'All types of raw and roasted nuts'),
('Chocolates', 'Premium chocolates and chocolate-coated products'),
('Gifts',      'Gift boxes and packaged sets'),
('Occasions',  'Special occasion packages and seasonal assortments');
 

CREATE TABLE Product (
    Product_ID INT AUTO_INCREMENT,
    Category_ID INT NOT NULL,
    Product_Name VARCHAR(128) NOT NULL,
    Price DECIMAL(10,2) NOT NULL,
    Description VARCHAR(255),
    CurrentStock INT NOT NULL DEFAULT 0,
    Disabled_Product BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (Product_ID),
    FOREIGN KEY (Category_ID) REFERENCES Category(Category_ID) ON DELETE RESTRICT ON UPDATE CASCADE
);
 
INSERT INTO Product (Category_ID, Product_Name, Price, Description, CurrentStock) VALUES
(1, 'Roasted Almonds',      25.00, 'Lightly salted roasted almonds, 500g',         120),
(1, 'Cashews',              35.00, 'Premium whole cashews, 500g',                   90),
(1, 'Mixed Nuts',           30.00, 'Assorted nut blend, 500g',                      75),
(1, 'Pistachios',           40.00, 'Syrian pistachios, 500g',                       60),
(1, 'Walnuts',              28.00, 'Shelled walnuts, 500g',                         85),
(2, 'Dark Chocolate Box',   45.00, 'Assorted dark chocolates, 24 pieces',           50),
(2, 'Milk Choc Truffles',   38.00, 'Handmade milk chocolate truffles, 16 pieces',   65),
(2, 'Choc-Coated Nuts',     42.00, 'Mixed nuts coated in dark chocolate, 400g',     55),
(3, 'Classic Nut Gift Box', 85.00, 'Curated selection of premium nuts in gift box', 25),
(3, 'Chocolate Basket',     95.00, 'Assorted chocolates in decorative basket',      20),
(4, 'Eid Special Package', 120.00, 'Festive nut and chocolate package for Eid',     30),
(4, 'Wedding Favour Box',   65.00, 'Small elegant boxes for wedding favours',       40);
 
 
CREATE TABLE Warehouse (
    Warehouse_ID INT AUTO_INCREMENT,
    Location VARCHAR(255) NOT NULL,
    Capacity INT NOT NULL,
    Disabled_Warehouse BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (Warehouse_ID)
);
 
INSERT INTO Warehouse (Location, Capacity) VALUES
('Ramallah Main Store — Back Room', 1000),
('Ramallah External Warehouse',     5000);

CREATE TABLE WarehouseStock (
    Warehouse_ID INT NOT NULL,
    Product_ID INT NOT NULL,
    Quantity INT NOT NULL DEFAULT 0,
    PRIMARY KEY (Warehouse_ID, Product_ID),
    FOREIGN KEY (Warehouse_ID) REFERENCES Warehouse(Warehouse_ID) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (Product_ID) REFERENCES Product(Product_ID) ON DELETE CASCADE ON UPDATE CASCADE
);
 
INSERT INTO WarehouseStock (Warehouse_ID, Product_ID, Quantity) VALUES
(1,1,40),(1,2,30),(1,3,25),(1,4,20),(1,5,30),
(1,6,15),(1,7,20),(1,8,18),(1,9,8), (1,10,7),(1,11,10),(1,12,12),
(2,1,80),(2,2,60),(2,3,50),(2,4,40),(2,5,55),
(2,6,35),(2,7,45),(2,8,37),(2,9,17),(2,10,13),(2,11,20),(2,12,28);
 

CREATE TABLE Supplier (
    Supplier_ID INT AUTO_INCREMENT,
    Supplier_Name VARCHAR(128) NOT NULL,
    Supplier_Email VARCHAR(128),
    Supplier_Address VARCHAR(255),
    Disabled_Supplier BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (Supplier_ID)
);

INSERT INTO Supplier (Supplier_Name, Supplier_Email, Supplier_Address) VALUES
('Al-Jabal Nuts Co.',      'sales@aljabal.ps',      'Nablus, Palestine'),
('Sweet Horizons Ltd.',    'info@sweethorizons.ps', 'Ramallah, Palestine'),
('Levant Chocolate House', 'orders@levantchoc.ps',  'Bethlehem, Palestine'),
('Golden Seeds Supplier',  'gs@goldenseeds.ps',     'Hebron, Palestine');

CREATE TABLE SupplierPhone (
    Phone_ID INT AUTO_INCREMENT,
    Supplier_ID INT NOT NULL,
    Phone_Number VARCHAR(20) NOT NULL,
    PRIMARY KEY (Phone_ID),
    FOREIGN KEY (Supplier_ID) REFERENCES Supplier(Supplier_ID) ON DELETE CASCADE ON UPDATE CASCADE
);
SHOW CREATE TABLE SupplierPhone;
DROP TABLE SupplierPhone;

INSERT INTO SupplierPhone
(Supplier_ID, Phone_Number)
VALUES
(1, '+970-59-123-4567'),
(2, '+970-59-234-5678'),
(3, '+970-59-345-6789'),
(4, '+970-59-456-7890');

USE Nut_shop;
SHOW TABLES;
 
CREATE TABLE SupplierProduct (
    Supplier_ID  INT NOT NULL,
    Product_ID   INT NOT NULL,
    Supply_Price DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (Supplier_ID, Product_ID),
    FOREIGN KEY (Supplier_ID) REFERENCES Supplier(Supplier_ID) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (Product_ID) REFERENCES Product(Product_ID) ON DELETE CASCADE ON UPDATE CASCADE
);
 
INSERT INTO SupplierProduct (Supplier_ID, Product_ID, Supply_Price) VALUES
(1,1,14.00),(1,2,20.00),(1,3,17.00),(1,4,24.00),(1,5,16.00),
(2,9,50.00),(2,10,55.00),(2,11,70.00),(2,12,38.00),
(3,6,27.00),(3,7,23.00),(3,8,25.00),
(4,1,13.50),(4,5,15.50),(4,8,26.00);
 
 
CREATE TABLE `Order` (
    Order_ID INT AUTO_INCREMENT,
    Customer_ID INT NOT NULL,
    Employee_ID INT NOT NULL,
    OrderDate DATE NOT NULL DEFAULT (CURRENT_DATE),
    OrderStatus ENUM('Pending', 'Completed', 'Cancelled') NOT NULL DEFAULT 'Pending',
    Disabled_Order BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (Order_ID),
    FOREIGN KEY (Customer_ID) REFERENCES Customer(Customer_ID) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (Employee_ID) REFERENCES Employee(Employee_ID) ON DELETE RESTRICT ON UPDATE CASCADE
);
SHOW CREATE TABLE `Order`;
DROP TABLE `Order`;

INSERT INTO `Order` (Customer_ID, Employee_ID, OrderDate, OrderStatus) VALUES
( 1, 2, '2024-04-01', 'Completed'),
( 2, 2, '2024-05-10', 'Completed'),
( 3, 5, '2024-06-15', 'Completed'),
( 4, 2, '2024-07-08', 'Completed'),
( 1, 5, '2024-08-20', 'Completed'),
( 5, 2, '2024-09-05', 'Completed'),
( 6, 5, '2024-10-12', 'Completed'),
( 2, 2, '2024-11-18', 'Completed'),
( 7, 5, '2024-12-03', 'Completed'),
( 1, 2, '2025-01-14', 'Completed'),
( 3, 5, '2025-02-22', 'Completed'),
( 8, 2, '2025-03-07', 'Completed'),
( 4, 5, '2025-04-19', 'Completed'),
( 9, 2, '2025-05-25', 'Completed'),
( 2, 5, '2025-06-11', 'Completed'),
(10, 2, '2025-07-04', 'Completed'),
( 5, 5, '2025-08-16', 'Completed'),
( 1, 2, '2025-09-28', 'Completed'),
( 6, 5, '2025-10-09', 'Completed'),
(11, 2, '2025-11-21', 'Completed'),
( 3, 5, '2025-12-05', 'Completed'),
( 7, 2, '2026-01-10', 'Completed'),
( 2, 5, '2026-02-14', 'Completed'),
(12, 2, '2026-03-08', 'Completed'),
( 1, 5, '2026-04-02', 'Completed'),
( 4, 2, '2026-05-17', 'Completed'),
( 8, 5, '2026-06-01', 'Completed'),
( 5, 2, '2026-06-10', 'Completed');
 

CREATE TABLE OrderItems (
    OrderItem_ID INT AUTO_INCREMENT,
    Order_ID INT NOT NULL,
    Product_ID INT NOT NULL,
    Quantity INT NOT NULL,
    PricePerItem DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (OrderItem_ID),
    FOREIGN KEY (Order_ID) REFERENCES `Order`(Order_ID) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (Product_ID) REFERENCES Product(Product_ID) ON DELETE RESTRICT ON UPDATE CASCADE
);
 
INSERT INTO OrderItems (Order_ID, Product_ID, Quantity, PricePerItem) VALUES
( 1, 1,2,25.00),( 1, 6,1,45.00),
( 2, 3,1,30.00),( 2, 7,2,38.00),
( 3, 2,2,35.00),( 3, 9,1,85.00),
( 4, 4,1,40.00),( 4, 8,1,42.00),
( 5, 1,3,25.00),( 5,11,1,120.00),
( 6, 5,2,28.00),( 6, 6,1,45.00),
( 7, 3,2,30.00),( 7,10,1,95.00),
( 8, 2,1,35.00),( 8, 7,2,38.00),
( 9, 1,3,25.00),( 9, 8,1,42.00),
(10, 4,2,40.00),(10, 6,1,45.00),
(11, 5,1,28.00),(11, 9,1,85.00),
(12, 3,3,30.00),(12, 7,1,38.00),
(13, 1,2,25.00),(13,11,1,120.00),
(14, 2,2,35.00),(14, 6,1,45.00),
(15, 4,1,40.00),(15,10,1,95.00),
(16, 1,4,25.00),(16, 8,2,42.00),
(17, 5,2,28.00),(17, 7,1,38.00),
(18, 3,2,30.00),(18, 6,1,45.00),
(19, 2,1,35.00),(19,12,1,65.00),
(20, 1,3,25.00),(20, 9,1,85.00),
(21, 4,2,40.00),(21, 7,2,38.00),
(22, 5,1,28.00),(22,10,1,95.00),
(23, 3,3,30.00),(23, 8,1,42.00),
(24, 1,2,25.00),(24,11,1,120.00),
(25, 2,3,35.00),(25, 6,2,45.00),
(26, 4,2,40.00),(26, 7,1,38.00),
(27, 1,2,25.00),(27, 9,1,85.00),
(28, 5,3,28.00),(28,12,1,65.00);
 
 CREATE TABLE Payment (
    Payment_ID INT AUTO_INCREMENT UNIQUE,
    Order_ID INT NOT NULL,
    PaymentAmount DECIMAL(10,2) NOT NULL,
    PaymentMethod ENUM('Cash', 'Card') NOT NULL,
    TransactionDate DATE NOT NULL DEFAULT (CURRENT_DATE),
    PRIMARY KEY (Payment_ID),
    FOREIGN KEY (Order_ID) REFERENCES `Order`(Order_ID) ON DELETE RESTRICT ON UPDATE CASCADE
);
 
 INSERT INTO Payment (Order_ID, PaymentAmount, PaymentMethod, TransactionDate) VALUES
( 1,  95.00, 'Cash', '2024-04-01'),
( 2, 106.00, 'Card', '2024-05-10'),
( 3, 155.00, 'Cash', '2024-06-15'),
( 4,  82.00, 'Card', '2024-07-08'),
( 5, 195.00, 'Cash', '2024-08-20'),
( 6, 101.00, 'Card', '2024-09-05'),
( 7, 155.00, 'Cash', '2024-10-12'),
( 8, 111.00, 'Card', '2024-11-18'),
( 9, 117.00, 'Cash', '2024-12-03'),
(10, 125.00, 'Card', '2025-01-14'),
(11, 113.00, 'Cash', '2025-02-22'),
(12, 128.00, 'Card', '2025-03-07'),
(13, 170.00, 'Cash', '2025-04-19'),
(14, 115.00, 'Card', '2025-05-25'),
(15, 135.00, 'Cash', '2025-06-11'),
(16, 184.00, 'Card', '2025-07-04'),
(17,  94.00, 'Cash', '2025-08-16'),
(18, 105.00, 'Card', '2025-09-28'),
(19, 100.00, 'Cash', '2025-10-09'),
(20, 160.00, 'Card', '2025-11-21'),
(21, 156.00, 'Cash', '2025-12-05'),
(22, 123.00, 'Card', '2026-01-10'),
(23, 132.00, 'Cash', '2026-02-14'),
(24, 170.00, 'Card', '2026-03-08'),
(25, 140.00, 'Cash', '2026-04-02'),
(26, 118.00, 'Card', '2026-05-17'),
(27, 135.00, 'Cash', '2026-06-01'),
(28, 149.00, 'Card', '2026-06-10');
 
 

CREATE TABLE Purchase (
    Purchase_ID INT AUTO_INCREMENT,
    Supplier_ID INT NOT NULL,
    Employee_ID INT NOT NULL,
    PurchaseDate DATE NOT NULL DEFAULT (CURRENT_DATE),
    Disabled_Purchase BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (Purchase_ID),
    FOREIGN KEY (Supplier_ID) REFERENCES Supplier(Supplier_ID) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (Employee_ID) REFERENCES Employee(Employee_ID) ON DELETE RESTRICT ON UPDATE CASCADE
);
 
 INSERT INTO Purchase (Supplier_ID, Employee_ID, PurchaseDate) VALUES
(1,1,'2024-03-20'),
(3,1,'2024-05-15'),
(2,3,'2024-07-10'),
(1,1,'2024-10-05'),
(4,3,'2025-01-08'),
(3,1,'2025-04-12'),
(1,3,'2025-07-20'),
(2,1,'2025-10-15'),
(1,3,'2026-01-10'),
(3,1,'2026-04-05');
 

 
CREATE TABLE PurchaseItems (
    PurchaseItem_ID INT AUTO_INCREMENT,
    Purchase_ID INT NOT NULL,
    Product_ID INT NOT NULL,
    Quantity INT NOT NULL,
    CostPerItem DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (PurchaseItem_ID),
    FOREIGN KEY (Purchase_ID) REFERENCES Purchase(Purchase_ID) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (Product_ID) REFERENCES Product(Product_ID) ON DELETE RESTRICT ON UPDATE CASCADE
);
 
INSERT INTO PurchaseItems (Purchase_ID, Product_ID, Quantity, CostPerItem) VALUES
(1,1,100,14.00),(1,2,80,20.00),(1,5,60,16.00),
(2,6,50,27.00), (2,7,60,23.00),(2,8,40,25.00),
(3,9,30,50.00), (3,10,25,55.00),(3,11,20,70.00),
(4,1,80,14.00), (4,3,70,17.00),(4,4,50,24.00),
(5,1,80,13.50), (5,5,60,15.50),(5,8,45,26.00),
(6,6,55,27.00), (6,7,50,23.00),(6,8,40,25.00),
(7,1,90,14.00), (7,2,65,20.00),(7,3,55,17.00),
(8,9,30,50.00), (8,10,25,55.00),(8,12,35,38.00),
(9,1,85,14.00), (9,4,50,24.00),(9,5,60,16.00),
(10,6,50,27.00),(10,7,40,23.00),(10,8,30,25.00);
 
 
CREATE TABLE InventoryMovement (
    Movement_ID INT AUTO_INCREMENT,
    Product_ID INT NOT NULL,
    Employee_ID INT NOT NULL,
    Purchase_ID INT DEFAULT NULL, 
    Order_ID INT DEFAULT NULL, 
    Warehouse_ID INT NOT NULL,
    QuantityChanged INT NOT NULL,
    MovementType ENUM('Sale', 'Restock', 'Damage') NOT NULL,
    Movement_Date DATE NOT NULL DEFAULT (CURRENT_DATE),
    PRIMARY KEY (Movement_ID),
    FOREIGN KEY (Product_ID)  REFERENCES Product(Product_ID) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (Employee_ID) REFERENCES Employee(Employee_ID) ON DELETE RESTRICT ON UPDATE CASCADE,
    FOREIGN KEY (Purchase_ID) REFERENCES Purchase(Purchase_ID) ON DELETE SET NULL ON UPDATE CASCADE,
    FOREIGN KEY (Order_ID)    REFERENCES `Order`(Order_ID) ON DELETE SET NULL ON UPDATE CASCADE,
    FOREIGN KEY (Warehouse_ID)REFERENCES Warehouse(Warehouse_ID) ON DELETE RESTRICT ON UPDATE CASCADE
);
 
 DROP TABLE InventoryMovement;
 
 INSERT INTO InventoryMovement
(Product_ID, Employee_ID, Purchase_ID, Order_ID, Warehouse_ID, QuantityChanged, MovementType, Movement_Date)
VALUES
(1,1,1,NULL,2, 100,'Restock','2024-03-20'),
(2,1,1,NULL,2,  80,'Restock','2024-03-20'),
(5,1,1,NULL,2,  60,'Restock','2024-03-20'),
(6,1,2,NULL,2,  50,'Restock','2024-05-15'),
(7,1,2,NULL,2,  60,'Restock','2024-05-15'),
(8,1,2,NULL,2,  40,'Restock','2024-05-15'),
(9,3,3,NULL,2,  30,'Restock','2024-07-10'),
(10,3,3,NULL,2, 25,'Restock','2024-07-10'),
(1,1,4,NULL,2,  80,'Restock','2024-10-05'),
(3,1,4,NULL,2,  70,'Restock','2024-10-05'),
(1,2,NULL, 1,1, -2,'Sale','2024-04-01'),
(6,2,NULL, 1,1, -1,'Sale','2024-04-01'),
(3,2,NULL, 2,1, -1,'Sale','2024-05-10'),
(7,2,NULL, 2,1, -2,'Sale','2024-05-10'),
(2,5,NULL, 3,1, -2,'Sale','2024-06-15'),
(9,5,NULL, 3,1, -1,'Sale','2024-06-15'),
(4,2,NULL, 4,1, -1,'Sale','2024-07-08'),
(8,2,NULL, 4,1, -1,'Sale','2024-07-08'),
(1,5,NULL, 5,1, -3,'Sale','2024-08-20'),
(11,5,NULL,5,1, -1,'Sale','2024-08-20'),
(5,2,NULL, 6,1, -2,'Sale','2024-09-05'),
(6,2,NULL, 6,1, -1,'Sale','2024-09-05'),
(3,5,NULL, 7,1, -2,'Sale','2024-10-12'),
(10,5,NULL,7,1, -1,'Sale','2024-10-12'),
(2,2,NULL, 8,1, -1,'Sale','2024-11-18'),
(7,2,NULL, 8,1, -2,'Sale','2024-11-18'),
(3,3,NULL,NULL,1, -2,'Damage','2024-05-20'),
(7,3,NULL,NULL,2, -3,'Damage','2024-09-18'),
(9,1,NULL,NULL,2, -2,'Damage','2025-02-14');

 
CREATE TABLE Review (
    Review_ID INT AUTO_INCREMENT,
    Customer_ID INT NOT NULL,
    Product_ID INT NOT NULL,
    Rating INT NOT NULL CHECK (Rating BETWEEN 1 AND 5),
    Comment VARCHAR(1024),
    ReviewDate DATE NOT NULL DEFAULT (CURRENT_DATE),
    PRIMARY KEY (Review_ID),
    CONSTRAINT uncp UNIQUE (Customer_ID, Product_ID),
    FOREIGN KEY (Customer_ID) REFERENCES Customer(Customer_ID)ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (Product_ID)  REFERENCES Product(Product_ID)ON DELETE CASCADE ON UPDATE CASCADE
);
SHOW CREATE TABLE Review;
DROP TABLE Review;
 
INSERT INTO Review (Customer_ID, Product_ID, Rating, Comment, ReviewDate) VALUES
( 1, 1,5,'Best almonds I have ever had, perfectly roasted!',       '2024-04-05'),
( 1, 6,4,'Great dark chocolate box, will buy again.',              '2024-04-06'),
( 2, 3,4,'Good mix of nuts, fresh and tasty.',                     '2024-05-14'),
( 2, 7,5,'Absolutely loved these truffles!',                       '2024-05-15'),
( 3, 2,4,'Cashews are premium quality.',                           '2024-06-18'),
( 3, 9,5,'Beautiful gift box, everyone loved it.',                 '2024-06-19'),
( 4, 4,3,'Good pistachios but a bit pricey.',                      '2024-07-12'),
( 4, 8,4,'Chocolate-coated nuts are addictive!',                   '2024-07-13'),
( 5, 5,5,'Freshest walnuts I have found in Ramallah.',             '2024-09-08'),
( 5,11,5,'The Eid package was stunning, perfect presentation.',    '2024-09-09'),
( 6, 3,4,'Mixed nuts are perfect for gatherings.',                 '2024-10-15'),
( 6,10,4,'Lovely basket, great for gifting.',                      '2024-10-16'),
( 7, 1,5,'Almonds are always fresh here.',                         '2024-12-06'),
( 7, 7,3,'Good truffles but expected more variety.',               '2024-12-07'),
( 8, 3,5,'Best mixed nuts in town.',                               '2025-03-10'),
( 9, 2,4,'Good cashews, will order again.',                        '2025-05-28'),
(10, 1,4,'Consistent quality every time.',                         '2025-07-07'),
(11, 9,5,'Perfect gift box for any occasion.',                     '2025-11-24'),
(12,11,4,'Eid package was well-presented and delicious.',          '2026-03-11');


ALTER TABLE Payment 
ADD CONSTRAINT uqorder UNIQUE (Order_ID);

-- ============================================================
-- CUSTOMER INTERFACE MIGRATION
-- ============================================================
USE Nut_Shop;

-- 1. Add password column to Customer (hashed with SHA-256)
ALTER TABLE Customer
ADD COLUMN Customer_Password VARCHAR(64) NOT NULL DEFAULT '';

-- 2. Give existing customers a default password: 'customer123'
--    SHA-256('customer123')
UPDATE Customer
SET Customer_Password = 'b041c0aeb35bb0fa4aa668ca5a920b590196fdaf9a00eb852c9b7f4d123cc6d6'
WHERE Customer_ID > 0;

-- 3. Convert existing employee passwords to SHA-256 hashes
--    (Login still works with the SAME passwords as before,
--     they are just stored hashed now)
UPDATE Employee SET Employee_Password = '9b8769a4a742959a2d0298c36fb70623f2dfacda8436237df08d8dfd5b37374c' WHERE Employee_ID = 1; -- pass123
UPDATE Employee SET Employee_Password = '7d3be1a12488d4e0cea40d0e04a50d287a22893cf13487879f6c958b115fbb97' WHERE Employee_ID = 2; -- sara2024
UPDATE Employee SET Employee_Password = '1f3790666897b4677dbda3fdb9b3ed1d2d8d31e82430b824f7bd7ee0e41f4421' WHERE Employee_ID = 3; -- omar789
UPDATE Employee SET Employee_Password = '97cf396b12982e31471157d600fabbd7182ca93e9601371c19f71bda85a657f6' WHERE Employee_ID = 4; -- lina456
UPDATE Employee SET Employee_Password = 'dc1dcfea7afe9dec8a0c698cddb08de36f72d446a2844d4f51c7f6cbb0f4c316' WHERE Employee_ID = 5; -- majd321

-- 4. Make Employee_Password long enough for the hash
ALTER TABLE Employee MODIFY Employee_Password VARCHAR(64) NOT NULL;

-- Verify
SELECT Customer_ID, Customer_FName, Customer_Password FROM Customer;
SELECT Employee_ID, Employee_FName, Employee_Password FROM Employee;

-- ============================================================
-- 5. Dedicated "Online Store" system employee
--    Used as the processor for customer self-service orders
--    so real employees' performance stats are not inflated.
--    Password hash = SHA-256('online_store_system')
-- ============================================================
INSERT INTO Employee
(Employee_FName, Employee_SName, Employee_Password, Employee_Role,
 Employee_Salary, Employee_HireDate, Employee_Phone)
VALUES
('Online', 'Store', 'not_a_login_account', 'Sales Employee', 0.00, CURDATE(), '');

-- Note the generated Employee_ID from this insert (probably 6)
-- and make sure ShopDAO.SYSTEM_EMPLOYEE_ID matches it:
SELECT Employee_ID, Employee_FName FROM Employee WHERE Employee_FName = 'Online';
	

