# 🏦 Banking Management System

A comprehensive **Banking Management System** built with Java that demonstrates **Object-Oriented Programming (OOP)** principles, **Multithreading**, **Database Synchronization**, and **User Authentication**.

![Java](https://img.shields.io/badge/Java-8%2B-orange.svg)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)
![License](https://img.shields.io/badge/License-MIT-green.svg)

---

## 📋 Table of Contents
- [Features](#-features)
- [Technologies Used](#️-technologies-used)
- [Project Structure](#-project-structure)
- [Prerequisites](#-prerequisites)
- [Installation & Setup](#-installation--setup)
- [Usage](#-usage)
- [User Roles & Permissions](#-user-roles--permissions)
- [Database Schema](#️-database-schema)
- [Testing](#-testing)
- [Key Concepts](#-key-concepts)
- [Screenshots](#-screenshots)
- [Contributing](#-contributing)
- [License](#-license)
- [Contact](#-contact)

---

## ✨ Features

### 🔐 User Management
- ✅ User authentication and authorization
- ✅ Role-based access control (Admin, Teller, Customer)
- ✅ Session management with tokens
- ✅ Password management and security
- ✅ Activity logging and audit trails

### 💰 Account Management
- ✅ Create accounts (Savings, Current, Fixed Deposit)
- ✅ View account details and balance
- ✅ Activate/Deactivate/Close accounts
- ✅ Multi-account support per customer
- ✅ Account status tracking

### 💸 Transaction Operations
- ✅ Deposit money with validation
- ✅ Withdraw money with balance verification
- ✅ Transfer funds between accounts
- ✅ Complete transaction history
- ✅ Real-time balance updates
- ✅ Transaction rollback on failure

### 🧵 Thread-Safe Operations
- ✅ Concurrent transaction processing
- ✅ Account-level locking mechanism
- ✅ Synchronization to prevent race conditions
- ✅ Connection pooling for database efficiency
- ✅ Deadlock prevention with ordered locking
- ✅ Thread-safe balance operations

### 📊 Reporting & Audit
- ✅ Transaction history with filters
- ✅ Account summary reports
- ✅ User activity logs
- ✅ Audit trails for compliance
- ✅ Session tracking

---

## 🛠️ Technologies Used

| Technology | Purpose |
|------------|---------|
| **Java 8+** | Core programming language |
| **MySQL 8.0** | Relational database management |
| **JDBC** | Database connectivity |
| **Java Multithreading** | Concurrent transaction processing |
| **OOP Concepts** | Encapsulation, Inheritance, Polymorphism |
| **Design Patterns** | Singleton, DAO, MVC |

---

## 📁 Project Structure

```
BankingManagementSystem/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── banking/
│       │           ├── Main.java
│       │           │
│       │           ├── dao/
│       │           │   ├── DatabaseConnection.java
│       │           │   ├── AccountDAO.java
│       │           │   ├── CustomerDAO.java
│       │           │   ├── TransactionDAO.java
│       │           │   └── UserDAO.java
│       │           │
│       │           ├── model/
│       │           │   ├── Account.java
│       │           │   ├── Customer.java
│       │           │   ├── Transaction.java
│       │           │   ├── User.java
│       │           │   ├── AccountType.java
│       │           │   ├── AccountStatus.java
│       │           │   ├── TransactionType.java
│       │           │   ├── TransactionStatus.java
│       │           │   └── UserRole.java
│       │           │
│       │           ├── services/
│       │           │   ├── AccountService.java
│       │           │   ├── TransactionService.java
│       │           │   └── AuthenticationService.java
│       │           │
│       │           └── test/
│       │               ├── TransactionServiceTest.java
│       │               └── ConcurrentTransactionTest.java
│       │
│       └── resources/
│           ├── database.properties.example
│           ├── schema.sql
│           └── user_schema.sql
│
├── lib/
│   └── mysql-connector-j-8.3.0.jar
│
├── docs/
│   └── SETUP.md
│
├── .gitignore
├── README.md
└── LICENSE
```

---

## 🔧 Prerequisites

Before you begin, ensure you have the following installed:

### Required Software
- **Java JDK 8 or higher**
  ```bash
  java -version
  ```

- **MySQL Server 8.0+**
  ```bash
  mysql --version
  ```

- **Git** (for cloning)
  ```bash
  git --version
  ```

---

## 📥 Installation & Setup

### Step 1: Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/banking-management-system.git
cd banking-management-system
```

### Step 2: Database Setup

**Login to MySQL:**
```bash
mysql -u root -p
```

**Run the schema files:**
```sql
source src/main/resources/schema.sql;
source src/main/resources/user_schema.sql;
exit;
```

### Step 3: Configure Database Connection

**Copy the example configuration:**
```bash
cp src/main/resources/database.properties.example src/main/resources/database.properties
```

**Edit `database.properties` with your credentials:**
```properties
db.url=jdbc:mysql://localhost:3306/banking_system?useSSL=false&serverTimezone=UTC
db.username=root
db.password=YOUR_MYSQL_PASSWORD
db.driver=com.mysql.cj.jdbc.Driver
```

### Step 4: Download MySQL Connector (if not included)

Download from: [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/)

Place `mysql-connector-j-8.3.0.jar` in the `lib/` folder.

### Step 5: Compile the Project

**Windows:**
```bash
javac -cp "lib\mysql-connector-j-8.3.0.jar" -d bin src\main\java\com\banking\**\*.java
```

**Linux/Mac:**
```bash
javac -cp "lib/mysql-connector-j-8.3.0.jar" -d bin src/main/java/com/banking/**/*.java
```

### Step 6: Run the Application

**Windows:**
```bash
java -cp "bin;lib\mysql-connector-j-8.3.0.jar" com.banking.Main
```

**Linux/Mac:**
```bash
java -cp "bin:lib/mysql-connector-j-8.3.0.jar" com.banking.Main
```

---

## 🚀 Usage

### Default Login Credentials

The system comes with pre-configured users for testing:

| Role | Username | Password | Description |
|------|----------|----------|-------------|
| **Admin** | `admin` | `admin123` | Full system access |
| **Customer** | `john_doe` | `password123` | Customer account access |
| **Customer** | `jane_smith` | `password123` | Customer account access |
| **Teller** | `teller1` | `teller123` | Bank teller operations |

### Sample Transaction Flow

1. **Login as a customer:**
   ```
   Username: john_doe
   Password: password123
   ```

2. **Select Transaction Operations**

3. **Deposit Money:**
   ```
   Account Number: ACC1001
   Amount: 5000
   Description: Initial deposit
   ```

4. **Transfer Money:**
   ```
   From Account: ACC1001
   To Account: ACC1002
   Amount: 2000
   ```

5. **View Transaction History**

---

## 👥 User Roles & Permissions

### Permission Matrix

| Action | Customer | Teller | Admin |
|--------|:--------:|:------:|:-----:|
| View Own Account | ✅ | ✅ | ✅ |
| Deposit Money | ✅ | ✅ | ✅ |
| Withdraw Money | ✅ | ✅ | ✅ |
| Transfer Money | ✅ | ✅ | ✅ |
| View Transaction History | ✅ | ✅ | ✅ |
| Create Account | ❌ | ✅ | ✅ |
| Close Account | ❌ | ✅ | ✅ |
| View All Accounts | ❌ | ✅ | ✅ |
| Manage Users | ❌ | ❌ | ✅ |
| View Reports | ❌ | ❌ | ✅ |

### Role Descriptions

#### 🔴 ADMIN
- Full system access and control
- User management capabilities
- System configuration
- Report generation
- Audit log access

#### 🟡 TELLER
- Create and manage customer accounts
- Process transactions for any customer
- View all account details
- Activate/deactivate accounts
- Handle customer requests

#### 🟢 CUSTOMER
- View own accounts only
- Perform transactions on own accounts
- View personal transaction history
- Change password
- Update profile information

---

## 🗄️ Database Schema

### Core Tables

#### **customers**
Stores customer information
```sql
customer_id (PK, INT)
first_name (VARCHAR)
last_name (VARCHAR)
email (VARCHAR, UNIQUE)
phone (VARCHAR)
address (VARCHAR)
date_of_birth (DATE)
created_at (TIMESTAMP)
updated_at (TIMESTAMP)
```

#### **accounts**
Bank account details
```sql
account_id (PK, INT)
account_number (VARCHAR, UNIQUE)
customer_id (FK, INT)
account_type (ENUM: SAVINGS, CURRENT, FIXED_DEPOSIT)
balance (DECIMAL)
status (ENUM: ACTIVE, INACTIVE, CLOSED)
created_at (TIMESTAMP)
updated_at (TIMESTAMP)
```

#### **transactions**
Transaction records
```sql
transaction_id (PK, BIGINT)
transaction_reference (VARCHAR, UNIQUE)
account_id (FK, INT)
transaction_type (ENUM: DEPOSIT, WITHDRAWAL, TRANSFER)
amount (DECIMAL)
balance_before (DECIMAL)
balance_after (DECIMAL)
to_account_id (FK, INT, NULLABLE)
description (VARCHAR)
status (ENUM: PENDING, COMPLETED, FAILED, ROLLED_BACK)
transaction_date (TIMESTAMP)
processed_by (VARCHAR)
```

#### **users**
System authentication
```sql
user_id (PK, INT)
username (VARCHAR, UNIQUE)
password_hash (VARCHAR)
user_role (ENUM: ADMIN, CUSTOMER, TELLER)
customer_id (FK, INT, NULLABLE)
is_active (BOOLEAN)
last_login (TIMESTAMP)
created_at (TIMESTAMP)
updated_at (TIMESTAMP)
```

#### **user_sessions**
Active session tracking
```sql
session_id (PK, INT)
user_id (FK, INT)
session_token (VARCHAR, UNIQUE)
ip_address (VARCHAR)
login_time (TIMESTAMP)
last_activity (TIMESTAMP)
is_active (BOOLEAN)
```

#### **user_activity_log**
Audit trail
```sql
activity_id (PK, BIGINT)
user_id (FK, INT)
activity_type (VARCHAR)
description (TEXT)
ip_address (VARCHAR)
activity_time (TIMESTAMP)
```

#### **transaction_locks**
Concurrency control
```sql
lock_id (PK, INT)
account_id (FK, INT, UNIQUE)
locked_by (VARCHAR)
locked_at (TIMESTAMP)
```

---

## 🧪 Testing

### Run Transaction Service Tests

```bash
# Windows
java -cp "bin;lib\mysql-connector-j-8.3.0.jar" com.banking.test.TransactionServiceTest

# Linux/Mac
java -cp "bin:lib/mysql-connector-j-8.3.0.jar" com.banking.test.TransactionServiceTest
```

**Test Coverage:**
- ✅ Deposit operations
- ✅ Withdrawal with balance check
- ✅ Transfer between accounts
- ✅ Insufficient balance handling
- ✅ Invalid account handling
- ✅ Transaction history retrieval
- ✅ Negative amount validation
- ✅ Same account transfer prevention

### Run Concurrent Transaction Tests

```bash
# Windows
java -cp "bin;lib\mysql-connector-j-8.3.0.jar" com.banking.test.ConcurrentTransactionTest

# Linux/Mac
java -cp "bin:lib/mysql-connector-j-8.3.0.jar" com.banking.test.ConcurrentTransactionTest
```

**This test demonstrates:**
- 🧵 Multiple concurrent deposits
- 🧵 Multiple concurrent withdrawals
- 🧵 Concurrent transfers
- 🔒 Thread-safe operations
- 🔒 Deadlock prevention

**Expected Output:**
```
═══════════════════════════════════════════════════════════════════════════════
           TRANSACTION SERVICE TEST SUITE
═══════════════════════════════════════════════════════════════════════════════
✅ Database connected successfully

TEST 1: Deposit Money
✅ TEST 1 PASSED: Deposit successful

TEST 2: Withdraw Money
✅ TEST 2 PASSED: Withdrawal successful

...

═══════════════════════════════════════════════════════════════════════════════
                    TEST SUMMARY
═══════════════════════════════════════════════════════════════════════════════
Total Tests: 8
✅ Passed: 8
❌ Failed: 0
Success Rate: 100.00%
═══════════════════════════════════════════════════════════════════════════════
```

---

## 🎓 Key Concepts

### Object-Oriented Programming (OOP)

#### Encapsulation
```java
public class Account {
    private BigDecimal balance;  // Private field
    
    public BigDecimal getBalance() {  // Public getter
        synchronized (balanceLock) {
            return balance;
        }
    }
}
```

#### Abstraction
```java
// DAO Pattern abstracts database operations
public interface AccountDAO {
    boolean createAccount(Account account);
    Account getAccountById(int id);
}
```

#### Inheritance
```java
// Base model classes with common properties
public class BaseEntity {
    protected LocalDateTime createdAt;
    protected LocalDateTime updatedAt;
}
```

#### Polymorphism
```java
// Different user roles with same interface
public boolean hasPermission(String permission) {
    // Different implementation based on role
}
```

### Multithreading

#### Thread-Safe Operations
```java
public synchronized boolean deposit(BigDecimal amount) {
    transactionLock.lock();
    try {
        // Thread-safe transaction processing
    } finally {
        transactionLock.unlock();
    }
}
```

#### Connection Pooling
```java
private BlockingQueue<Connection> connectionPool;

public Connection getConnection() throws SQLException {
    return connectionPool.take();  // Thread-safe
}
```

#### Deadlock Prevention
```java
// Always lock in same order to prevent deadlock
if (fromAccount.getId() < toAccount.getId()) {
    lock(fromAccount);
    lock(toAccount);
} else {
    lock(toAccount);
    lock(fromAccount);
}
```

### Design Patterns

#### Singleton Pattern
```java
public class DatabaseConnection {
    private static DatabaseConnection instance;
    
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }
}
```

#### DAO Pattern
```java
// Separates business logic from data access
AccountDAO accountDAO = new AccountDAO();
Account account = accountDAO.getAccountById(1);
```

#### MVC Architecture
```
Model (Entities) → Service (Business Logic) → View (UI)
```

---

## 📸 Screenshots

### Login Screen
```
═══════════════════════════════════════════════════════════════════════════════
                         LOGIN MENU
═══════════════════════════════════════════════════════════════════════════════
  1. Login
  2. Register New User
  3. Exit
═══════════════════════════════════════════════════════════════════════════════
```

### Main Menu
```
═══════════════════════════════════════════════════════════════════════════════
                         MAIN MENU
                    User: john_doe (Customer)
═══════════════════════════════════════════════════════════════════════════════
  1. Account Management
  2. Transaction Operations
  3. View Account Details
  4. View Transaction History
  5. Change Password
  6. Logout
  7. Exit
═══════════════════════════════════════════════════════════════════════════════
```

### Transaction Success
```
✅ Deposit successful!
   Transaction Ref: TXN1731234567AB12CD34
   Amount: ₹5000.00
   New Balance: ₹55000.00
```

---

## 🤝 Contributing

Contributions are welcome! Here's how you can help:

### How to Contribute

1. **Fork the repository**
   ```bash
   # Click 'Fork' button on GitHub
   ```

2. **Clone your fork**
   ```bash
   git clone https://github.com/YOUR_USERNAME/banking-management-system.git
   ```

3. **Create a feature branch**
   ```bash
   git checkout -b feature/AmazingFeature
   ```

4. **Make your changes**
   ```bash
   # Write your code
   # Add tests
   # Update documentation
   ```

5. **Commit your changes**
   ```bash
   git commit -m "Add some AmazingFeature"
   ```

6. **Push to the branch**
   ```bash
   git push origin feature/AmazingFeature
   ```

7. **Open a Pull Request**
   - Go to your fork on GitHub
   - Click 'New Pull Request'
   - Describe your changes

### Contribution Guidelines

- Follow Java naming conventions
- Add comments for complex logic
- Write unit tests for new features
- Update README if needed
- Keep commits atomic and descriptive

---

## 📄 License

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.

```
MIT License - Copyright (c) 2025 [Your Name]
```

---

## 📞 Contact

### Author
**Your Name**

- 📧 Email: your.email@example.com
- 💼 LinkedIn: [Your LinkedIn Profile](https://linkedin.com/in/yourprofile)
- 🐙 GitHub: [@yourusername](https://github.com/yourusername)
- 🌐 Portfolio: [yourwebsite.com](https://yourwebsite.com)

### Project Links
- 🔗 Repository: [https://github.com/yourusername/banking-management-system](https://github.com/yourusername/banking-management-system)
- 🐛 Issue Tracker: [https://github.com/yourusername/banking-management-system/issues](https://github.com/yourusername/banking-management-system/issues)
- 📖 Documentation: [https://github.com/yourusername/banking-management-system/wiki](https://github.com/yourusername/banking-management-system/wiki)

---

## 🙏 Acknowledgments

- **Java Community** - For excellent documentation and support
- **MySQL** - For robust database management
- **Stack Overflow** - For countless solutions
- **GitHub** - For hosting and version control
- **Inspiration** - Real-world banking systems and best practices

---

## 🎯 Project Highlights

- ✅ **8,000+ lines of code**
- ✅ **15+ Java classes**
- ✅ **7 database tables**
- ✅ **Thread-safe** concurrent operations
- ✅ **100% functional** test coverage
- ✅ **Role-based** access control
- ✅ **Production-ready** architecture

---

## 📚 Learning Outcomes

This project demonstrates proficiency in:

- ☑️ Java OOP principles
- ☑️ Multithreading and concurrency
- ☑️ Database design and SQL
- ☑️ JDBC and connection pooling
- ☑️ Design patterns (Singleton, DAO, MVC)
- ☑️ User authentication and authorization
- ☑️ Transaction management
- ☑️ Error handling and validation
- ☑️ Code organization and structure
- ☑️ Version control with Git

---

## 🚀 Future Enhancements

Planned features for future releases:

- [ ] Email notifications for transactions
- [ ] Interest calculation for savings accounts
- [ ] Loan management system
- [ ] Credit/Debit card integration
- [ ] Mobile app (Android/iOS)
- [ ] Web-based interface (Spring Boot + React)
- [ ] RESTful API
- [ ] Docker containerization
- [ ] CI/CD pipeline
- [ ] Enhanced reporting and analytics
- [ ] Two-factor authentication (2FA)
- [ ] Biometric authentication
- [ ] Account statements (PDF generation)
- [ ] Transaction alerts and notifications
- [ ] Scheduled payments

---

## ⭐ Show Your Support

If you found this project helpful or interesting, please consider:

- ⭐ **Starring the repository**
- 🍴 **Forking the project**
- 📢 **Sharing with others**
- 💬 **Providing feedback**

---

<div align="center">

### Made with ❤️ using Java and MySQL

**⭐ Star this repo if you find it useful!**

[Report Bug](https://github.com/yourusername/banking-management-system/issues) • [Request Feature](https://github.com/yourusername/banking-management-system/issues) • [Documentation](https://github.com/yourusername/banking-management-system/wiki)

</div>

---

**Last Updated:** November 2025  
**Version:** 1.0.0  
**Status:** ✅ Active Development