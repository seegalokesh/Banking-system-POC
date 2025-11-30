# 🏦 Banking System POC - Full Stack Implementation

A complete **Proof of Concept** of a simplified banking system demonstrating modern full-stack development with a focus on security, transaction processing, and role-based access control.

## 📋 Project Overview

This POC consists of **3 interconnected systems**:

1. **System 1 (Gateway)** - Transaction entry point with validation and routing
2. **System 2 (Core Banking)** - Card validation, PIN authentication, and transaction processing
3. **Banking UI (React)** - Customer and Admin web interface

### Key Features

✅ **Two-Tier Transaction Processing** - Requests validated in System 1, processed in System 2  
✅ **Card Range Validation** - Only Visa cards (starting with '4') are accepted  
✅ **Secure PIN Hashing** - SHA-256 hashing, plain-text PINs never stored  
✅ **Transaction Types** - Withdrawals and Top-ups supported  
✅ **Role-Based UI** - Separate dashboards for customers and administrators  
✅ **In-Memory Database** - H2 database for quick testing  
✅ **Comprehensive Audit Trail** - All transactions logged with reasons  
✅ **Java 21 LTS** - Latest Java runtime for modern language features  

---

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Banking UI (React 18)                      │
│                   Port: 5173 (Vite Dev)                       │
│  ┌─────────────────────┐        ┌──────────────────────┐    │
│  │  Login              │        │  Customer Dashboard  │    │
│  │  - Demo Credentials │   OR   │  - View Balance      │    │
│  │  - Quick Login      │        │  - Transactions      │    │
│  │                     │        │  - Top-up Form       │    │
│  └─────────────────────┘        └──────────────────────┘    │
│                                                                │
│  ┌──────────────────────────────────────────────────────┐    │
│  │         Admin Dashboard                               │    │
│  │         - All Transactions                            │    │
│  │         - Statistics & Filtering                      │    │
│  │         - Masked Card Numbers                         │    │
│  └──────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
         ↓ HTTP Calls ↓                    ↓ HTTP Calls ↓
┌──────────────────────┐          ┌──────────────────────┐
│  System 1: Gateway   │          │ System 2: Core Bank  │
│  Port: 8081          │          │ Port: 8082           │
│                      │          │                      │
│  /api/v1/            │          │ /api/v1/             │
│  ├─ /transaction     │          │ ├─ /process          │
│  └─ /health          │    →→→   │ ├─ /transactions/*   │
│                      │          │ ├─ /admin/transact   │
│  Validation:         │          │ └─ /health           │
│  • Card range check  │          │                      │
│  • PIN check         │          │ Processing:          │
│  • Amount > 0        │          │ • PIN verification   │
│  • Type valid        │          │ • Balance check      │
│                      │          │ • Transaction log    │
└──────────────────────┘          └──────────────────────┘
```

---

## 🚀 Getting Started

### Prerequisites

- **Java 21 LTS** or higher - [Download](https://www.oracle.com/java/technologies/downloads/)
- **Node.js 18+** and npm - [Download](https://nodejs.org/)
- **Maven 3.9+** - Usually included with Java IDEs
- **Git** for version control

### Quick Start (5 minutes)

#### 1. Clone the Repository

```bash
git clone <your-repo-url>
cd banking-system-poc
```

#### 2. Start System 2 (Core Banking) - FIRST

```bash
cd system2-corebank
mvn spring-boot:run
```

✅ You should see:
```
✓ Seeded Card 1: 4123456789012345 (PIN: 1234, Balance: $1000.00)
✓ Seeded Card 2: 4111111111111111 (PIN: 5678, Balance: $2000.00)
System 2 running on http://localhost:8082
```

#### 3. Start System 1 (Gateway) - SECOND (New Terminal)

```bash
cd system1-gateway
mvn spring-boot:run
```

✅ You should see:
```
System 1 running on http://localhost:8081
```

#### 4. Start React UI - THIRD (New Terminal)

```bash
cd banking-ui
npm install
npm start
```

✅ Opens automatically at `http://localhost:5173`

---

## 🔐 Security Features

### PIN Hashing (SHA-256)

```java
// PIN is never stored in plain text
String pinHash = DigestUtils.sha256Hex("1234");
// Stored: 03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f0dd5185e926

// During verification, input PIN is hashed and compared
boolean isValid = storedHash.equals(DigestUtils.sha256Hex(inputPin));
```

### Card Range Validation

```java
// Only cards starting with '4' (Visa) are accepted
if (!cardNumber.startsWith("4")) {
    return error("Card range not supported");
}
```

---

## 📱 Demo Credentials

### Customer Account
- **Username:** `cust1`
- **Password:** `pass`
- **Card:** `4123456789012345`
- **PIN:** `1234`
- **Initial Balance:** `$1000.00`

### Super Admin Account
- **Username:** `admin`
- **Password:** `admin`
- **Access:** View all system transactions

---

## 🧪 API Testing with curl

### Health Checks

```bash
# System 1 Health
curl http://localhost:8081/api/v1/health

# System 2 Health
curl http://localhost:8082/api/v1/health
```

### Successful Top-up

```bash
curl -X POST http://localhost:8081/api/v1/transaction \
  -H "Content-Type: application/json" \
  -d '{
    "cardNumber": "4123456789012345",
    "pin": "1234",
    "amount": 100.00,
    "type": "topup"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Transaction processed successfully",
  "newBalance": 1100.00,
  "transactionId": 1
}
```

### Invalid Card Range (Decline)

```bash
curl -X POST http://localhost:8081/api/v1/transaction \
  -H "Content-Type: application/json" \
  -d '{
    "cardNumber": "5123456789012345",
    "pin": "1234",
    "amount": 50.00,
    "type": "topup"
  }'
```

**Response:**
```json
{
  "success": false,
  "message": "Card range not supported",
  "reason": "Only cards starting with '4' (Visa) are supported"
}
```

### Invalid PIN

```bash
curl -X POST http://localhost:8081/api/v1/transaction \
  -H "Content-Type: application/json" \
  -d '{
    "cardNumber": "4123456789012345",
    "pin": "9999",
    "amount": 50.00,
    "type": "topup"
  }'
```

**Response:**
```json
{
  "success": false,
  "message": "Invalid PIN",
  "reason": "Invalid PIN"
}
```

### Get Transaction History

```bash
curl "http://localhost:8082/api/v1/transactions/4123456789012345?pin=1234"
```

**Response:**
```json
[
  {
    "id": 1,
    "cardNumber": "4123456789012345",
    "transactionType": "topup",
    "amount": 100.00,
    "timestamp": "2024-11-30 14:30:45",
    "status": "SUCCESS",
    "reason": "Transaction processed successfully",
    "balanceAfter": 1100.00
  }
]
```

### Get All Transactions (Admin)

```bash
curl http://localhost:8082/api/v1/admin/transactions
```

---

## 📊 Test Scenarios

### ✅ Scenario 1: Successful Top-up
1. Open http://localhost:5173
2. Click "Demo as Customer"
3. Click "Add Top-up"
4. Enter $50
5. Confirm
6. ✅ Balance increases to $1050

### ✅ Scenario 2: Admin Views Transactions
1. Click "Demo as Admin"
2. See statistics and complete audit trail
3. Filter by status or type
4. View masked card numbers

### ❌ Scenario 3: Invalid Card Range
1. Try to process with card starting with '5'
2. ❌ "Card range not supported"

### ❌ Scenario 4: Wrong PIN
1. Try wrong PIN (9999)
2. ❌ "Invalid PIN"

### ❌ Scenario 5: Insufficient Balance
1. Try to withdraw $2000 with $1050 balance
2. ❌ "Insufficient balance"

---

## 🗂️ Project Structure

```
banking-system-poc/
├── system1-gateway/           # Transaction Gateway (Port 8081)
│   ├── pom.xml
│   └── src/main/java/com/bank/poc/gateway/
│       ├── GatewayApplication.java
│       ├── controller/TransactionController.java
│       ├── service/GatewayService.java
│       └── dto/{Request, Response}.java
│
├── system2-corebank/          # Core Banking (Port 8082)
│   ├── pom.xml
│   └── src/main/java/com/bank/poc/core/
│       ├── CoreBankApplication.java
│       ├── entity/{Card, TransactionRecord}.java
│       ├── repository/{CardRepository, TransactionRepository}.java
│       ├── service/CardService.java
│       ├── controller/ProcessingController.java
│       └── dto/{Request, Response, DTO}.java
│
└── banking-ui/                # React Frontend (Port 5173)
    ├── package.json
    ├── src/
    │   ├── App.jsx
    │   ├── services/api.js
    │   ├── components/Login.jsx
    │   └── pages/{CustomerDashboard, AdminDashboard}.jsx
    └── index.html
```

---

## 🔄 Transaction Flow

1. **Client** → System 1: `POST /transaction` {cardNumber, pin, amount, type}
2. **System 1** validates card range, PIN, amount, type
3. **System 1** → System 2: `POST /process` (forward request)
4. **System 2** verifies PIN hash, checks balance, updates balance
5. **System 2** logs transaction with status
6. **System 2** → System 1: Response {success, newBalance}
7. **System 1** → **Client**: Final response

---

## 🐛 Troubleshooting

### "Connection refused" to System 2
```bash
# Make sure System 2 is running
cd system2-corebank
mvn spring-boot:run
```

### "Failed to load transaction history"
- Verify System 2 is running on port 8082
- Verify correct PIN (1234)
- Check browser console for errors

### React won't start
```bash
cd banking-ui
rm -rf node_modules package-lock.json
npm install
npm start
```

---

## 📚 Database Details

**H2 Console:** http://localhost:8082/h2-console
- **JDBC URL:** jdbc:h2:mem:corebankdb
- **User:** sa
- **Password:** (empty)

---

## ✨ Key Technologies

- ✅ **Java 21 LTS** with Spring Boot 3.3.4
- ✅ **React 18** with Vite
- ✅ **SHA-256 PIN Hashing** (Apache Commons Codec)
- ✅ **H2 In-Memory Database**
- ✅ **REST APIs** with proper validation
- ✅ **Role-Based Access Control**
- ✅ **Complete Audit Trail**

---

## 🎯 Learning Outcomes

This POC teaches:
- Microservices architecture
- Secure authentication & authorization
- Transaction processing & consistency
- RESTful API design
- Full-stack development
- Database design & queries
- Error handling & validation
- UI/UX with React

---

**Ready to test? Start from the Quick Start section above!** 🚀
```bash
curl http://localhost:8082/transactions
```

Get card info:
```bash
curl http://localhost:8082/card/4123456789012345
```

Notes:
- PINs are hashed with SHA-256 before storage and compared via hash; plain-text PINs are never stored.
- This is a minimal educational POC; production systems require robust security, authentication, HTTPS, logging controls, and more.
#   B a n k i n g - s y s t e m - P O C  
 