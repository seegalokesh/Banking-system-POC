# 🚀 Banking System POC - Complete Setup & Run Guide

## Overview

This document provides step-by-step instructions to set up and run the complete banking system POC with all three components.

---

## ✅ Prerequisites Verification

Before starting, verify you have:

```bash
# Check Java version (should be 21+)
java -version
# Output: openjdk version "21.0.8" 2024-07-16

# Check Maven version (should be 3.9+)
mvn -version
# Output: Apache Maven 3.9.11

# Check Node.js version (should be 18+)
node --version
# Output: v18.x.x or higher

# Check npm version
npm --version
# Output: 9.x.x or higher
```

If any are missing, install them from:
- Java 21: https://www.oracle.com/java/technologies/downloads/
- Maven: https://maven.apache.org/download.cgi
- Node.js: https://nodejs.org/

---

## 📋 Installation Steps

### Step 1: Clone or Extract Repository

```bash
# If from GitHub
git clone <repository-url>
cd banking-system-poc

# If from ZIP file
unzip banking-system-poc.zip
cd banking-system-poc
```

### Step 2: Build Backend Systems

Both systems use Maven for dependency management and building.

#### Build System 2 (Core Banking)

```bash
cd system2-corebank

# Download dependencies and compile
mvn clean install

# You should see:
# [INFO] Building system2-corebank 0.0.1-SNAPSHOT
# [INFO] ----
# [INFO] BUILD SUCCESS
```

#### Build System 1 (Gateway)

```bash
cd ../system1-gateway

# Download dependencies and compile
mvn clean install

# You should see:
# [INFO] Building system1-gateway 0.0.1-SNAPSHOT
# [INFO] ----
# [INFO] BUILD SUCCESS
```

#### Build React Frontend

```bash
cd ../banking-ui

# Install npm dependencies
npm install

# You should see:
# added XXX packages in XX seconds
```

---

## 🏃 Running the Systems

**Important:** Start systems in this exact order:
1. System 2 (Core Bank) - **FIRST**
2. System 1 (Gateway) - **SECOND**
3. React UI (Frontend) - **THIRD**

Each system needs its own terminal window.

### Terminal 1: Start System 2 (Core Banking)

```bash
cd system2-corebank

# Run the Spring Boot application
mvn spring-boot:run
```

**Expected Output:**

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot v3.3.4 :: 

2024-11-30 14:30:00.123  INFO 12345 --- [main] com.bank.poc.core.CoreBankApplication   : Starting CoreBankApplication
...
2024-11-30 14:30:05.456  INFO 12345 --- [main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port(s): 8082
✓ Seeded Card 1: 4123456789012345 (PIN: 1234, Balance: $1000.00)
✓ Seeded Card 2: 4111111111111111 (PIN: 5678, Balance: $2000.00)
```

✅ System 2 is ready when you see the port message.

### Terminal 2: Start System 1 (Gateway)

```bash
cd system1-gateway

# Run the Spring Boot application
mvn spring-boot:run
```

**Expected Output:**

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot v3.3.4 :: 

2024-11-30 14:30:06.789  INFO 12346 --- [main] com.bank.poc.gateway.GatewayApplication : Starting GatewayApplication
...
2024-11-30 14:30:10.123  INFO 12346 --- [main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port(s): 8081
```

✅ System 1 is ready when you see the port message.

### Terminal 3: Start React Frontend

```bash
cd banking-ui

# Run the development server
npm start
```

**Expected Output:**

```
> banking-ui@0.0.1 start
> vite

  VITE v5.0.0  ready in 245 ms

  ➜  Local:   http://localhost:5173/
  ➜  press h to show help
```

✅ React is ready. Open http://localhost:5173 in your browser.

---

## 🧪 Quick Test

### Test 1: API Health Checks

```bash
# Check System 1
curl http://localhost:8081/api/v1/health

# Expected: System 1 - Gateway is running

# Check System 2
curl http://localhost:8082/api/v1/health

# Expected: System 2 - Core Bank is running
```

### Test 2: Process a Top-up via API

```bash
curl -X POST http://localhost:8081/api/v1/transaction \
  -H "Content-Type: application/json" \
  -d '{
    "cardNumber": "4123456789012345",
    "pin": "1234",
    "amount": 50.00,
    "type": "topup"
  }'
```

**Expected Response:**
```json
{
  "success": true,
  "message": "Transaction processed successfully",
  "newBalance": 1050.00,
  "transactionId": 1
}
```

### Test 3: Browser UI Test

1. Open http://localhost:5173 in your browser
2. Click "Demo as Customer"
3. You should see:
   - Current balance: $1050.00
   - Transaction history with 1 entry
   - Option to add top-up

---

## 📱 User Interface Tour

### Login Page (http://localhost:5173/login)

- **Customer Demo Button:**
  - Username: cust1
  - Password: pass
  - Card: 4123456789012345
  - PIN: 1234

- **Admin Demo Button:**
  - Username: admin
  - Password: admin

### Customer Dashboard

Features:
- 💳 Display current balance
- 💰 Add top-up form
- 📊 Transaction history table
- 🔄 Real-time balance updates

### Admin Dashboard

Features:
- 📊 Statistics cards (Total, Success, Failed, Amount)
- 🔍 Transaction filter (All, Success, Failed, Top-ups, Withdrawals)
- 📋 Complete transaction log with masked cards
- ⟳ Refresh button for live updates

---

## 🔍 Database Access

### H2 Console (System 2)

H2 in-memory database can be accessed via web console:

**URL:** http://localhost:8082/h2-console

**Connection Settings:**
- Driver: `org.h2.Driver`
- JDBC URL: `jdbc:h2:mem:corebankdb`
- User Name: `sa`
- Password: (leave empty)

**Tables:**
- `CARD` - Card details
- `TRANSACTION_RECORD` - Transaction log

---

## 🛑 Stopping the Systems

In each terminal, press `Ctrl+C` to stop the application:

```bash
# Each system will show:
# [INFO] BUILD SUCCESS or [INFO] Reactor Summary

# All systems are now stopped
```

---

## 🐛 Common Issues & Solutions

### Issue: "Connection Refused" on Port 8082

**Problem:** System 2 won't start or is already running on that port

**Solution:**
```bash
# Find process using port 8082 (Windows)
netstat -ano | findstr :8082

# Kill the process (replace PID)
taskkill /PID <PID> /F

# Or change the port in system2-corebank/src/main/resources/application.properties
server.port=8083  # Change from 8082
```

### Issue: "Port Already in Use" Error

**Problem:** Another application is using ports 5173, 8081, or 8082

**Solution:**
```bash
# Stop all Java processes
pkill -f java

# Stop Node processes
pkill -f node

# Then restart the systems
```

### Issue: Maven Build Fails - "Not a Valid Maven Project"

**Problem:** `pom.xml` not found

**Solution:**
```bash
# Make sure you're in the correct directory
pwd  # Should show: .../banking-system-poc

cd system2-corebank
ls pom.xml  # Should exist

# Then try again
mvn clean install
```

### Issue: NPM Install Fails - "Permission Denied"

**Problem:** Permission issues with node_modules

**Solution:**
```bash
cd banking-ui

# Clear cache
npm cache clean --force

# Remove node_modules and package-lock
rm -rf node_modules package-lock.json

# Reinstall
npm install
```

### Issue: "Cannot GET /" in Browser

**Problem:** Vite server not fully started or wrong URL

**Solution:**
```bash
# Check if Vite is running (should show port 5173)
npm start

# Open exact URL from terminal output
# Usually: http://localhost:5173

# Not: http://localhost:3000 (Next.js default)
```

---

## 🧬 Architecture Verification

After all systems are running, verify the architecture:

```bash
# Terminal 4 - Test inter-system communication

# Check System 1 can reach System 2
curl -X POST http://localhost:8081/api/v1/transaction \
  -H "Content-Type: application/json" \
  -d '{
    "cardNumber": "4123456789012345",
    "pin": "1234",
    "amount": 10.00,
    "type": "topup"
  }'

# Response should show: "success": true

# Check transaction was logged in System 2
curl "http://localhost:8082/api/v1/transactions/4123456789012345?pin=1234" | python -m json.tool

# Should show transaction with ID 2 (or higher)
```

---

## 📊 Testing Checklist

Complete all these tests to verify the system works:

- [ ] Both Java backends compile successfully
- [ ] System 2 seeds test data on startup
- [ ] System 1 starts without errors
- [ ] React frontend loads at http://localhost:5173
- [ ] Customer login works (cust1/pass)
- [ ] Admin login works (admin/admin)
- [ ] Can view customer balance
- [ ] Can perform top-up transaction
- [ ] Transaction appears in history
- [ ] Admin can view all transactions
- [ ] API curl tests return correct responses
- [ ] Invalid card range is rejected
- [ ] Invalid PIN is rejected
- [ ] Insufficient balance is rejected

---

## 📚 Additional Resources

### Development Tools

- **IntelliJ IDEA Community**: https://www.jetbrains.com/idea/download/
  - Best for Java development
  - Built-in support for Spring Boot

- **Visual Studio Code**: https://code.visualstudio.com/
  - Good for React development
  - Extensions: ES7, REST Client, Thunder Client

- **Postman**: https://www.postman.com/downloads/
  - API testing client
  - Can import curl commands

- **H2 Console**: Already included in Spring Boot
  - Access at http://localhost:8082/h2-console

### Learning Resources

- Spring Boot Docs: https://spring.io/projects/spring-boot
- React Docs: https://react.dev
- RESTful API Best Practices: https://restfulapi.net/
- Security Best Practices: https://owasp.org/

---

## 🎯 Next Steps

After successful setup:

1. **Modify Test Data:**
   - Edit `CoreBankApplication.java` to change seeded cards

2. **Add New Endpoints:**
   - Create endpoints for balance inquiry
   - Add transaction cancellation

3. **Enhance Security:**
   - Add Spring Security authentication
   - Implement JWT tokens
   - Add rate limiting

4. **Database Upgrade:**
   - Replace H2 with PostgreSQL
   - Add database migrations with Flyway

5. **Deployment:**
   - Dockerize the applications
   - Deploy to cloud (AWS, Azure, GCP)
   - Set up CI/CD pipeline

---

## 📞 Support

If you encounter issues:

1. **Check logs:**
   - Java logs in console
   - Browser developer console (F12)

2. **Verify services:**
   - http://localhost:8081/api/v1/health
   - http://localhost:8082/api/v1/health
   - http://localhost:5173 (browser)

3. **Test API directly:**
   - Use curl commands in this guide
   - Use Postman to test endpoints

4. **Check ports:**
   - 8081 for System 1
   - 8082 for System 2
   - 5173 for React (may vary if port is in use)

---

## ✨ Congratulations!

You have successfully set up a complete banking system POC with:
- ✅ Two interconnected Spring Boot services
- ✅ React frontend with routing
- ✅ Secure PIN hashing
- ✅ Transaction processing
- ✅ Role-based access control
- ✅ Complete audit trail

**Happy Banking! 🏦**
