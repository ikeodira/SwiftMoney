# SwiftMoney Application

A Spring Boot REST API application for simulating money transfer operations between bank accounts with commission calculation and daily summaries.

## Features

✅ **Transfer Processing** - Process money transfers between accounts with automatic fee calculation  
✅ **Transaction Management** - Retrieve and filter transactions by status, account, and date range  
✅ **Commission Calculation** - Automated scheduled job to calculate commissions (20% of transaction fee)  
✅ **Daily Summaries** - Generate daily transaction summaries automatically or on-demand  
✅ **Transaction Fee** - 0.5% of transfer amount with a maximum cap of 100  

## Technology Stack

- Java 17+
- Spring Boot 3.2.0
- Spring Data JPA
- PostgreSQL 15
- Docker & Docker Compose
- Lombok
- Maven

## Prerequisites

- [Docker](https://docs.docker.com/get-docker/)
- [Docker Compose](https://docs.docker.com/compose/install/)

## Quick Start

### Running the Application

To start the application and the PostgreSQL database, run the following command in the root directory of the project:

```bash
docker-compose up -d
```

This command will:
1. Start a PostgreSQL 15 container
2. Start the SwiftMoney application container

### Accessing the Application

Once the application is running, you can access it at:
- **Application URL**: `http://localhost:8080`
- **Health Check**: `http://localhost:8080/actuator/health`

### Database Configuration

The application connects to PostgreSQL with the following credentials:
- **Host**: `localhost` (mapped to port 5432)
- **Database Name**: `swiftmoney`
- **Username**: `postgres`
- **Password**: `password`

### Stopping the Application

To stop the application and remove the containers:
```bash
docker-compose down
```

To stop and also remove the database volume (WARNING: this will delete all data):
```bash
docker-compose down -v
```

## API Endpoints

### 1. Process Transfer

Transfer money from one account to another.

**Endpoint:** `POST /api/transactions/transfer`

**Request Body:**
```json
{
  "sourceAccountNumber": "1234567890",
  "destinationAccountNumber": "0987654321",
  "amount": 10000.00,
  "description": "Payment for services"
}
```

**Response (Success):**
```json
{
  "transactionReference": "TXN1737028800123ABC",
  "sourceAccountNumber": "1234567890",
  "destinationAccountNumber": "0987654321",
  "amount": 10000.00,
  "transactionFee": 50.00,
  "billedAmount": 10050.00,
  "description": "Payment for services",
  "status": "SUCCESS",
  "statusMessage": "Transfer successful",
  "dateCreated": "2025-01-16T10:30:00"
}
```

**Response (Insufficient Balance):**
```json
{
  "transactionReference": "TXN1737028800456DEF",
  "sourceAccountNumber": "1234567890",
  "destinationAccountNumber": "0987654321",
  "amount": 100000.00,
  "transactionFee": 100.00,
  "billedAmount": 100100.00,
  "description": "Large payment",
  "status": "FAILED",
  "statusMessage": "Insufficient balance",
  "dateCreated": "2025-01-16T10:31:00"
}
```

### 2. Get Transactions

Retrieve transactions with optional filters.

**Endpoint:** `GET /api/transactions`

**Query Parameters:**
- `status` (optional): Filter by status (SUCCESS, FAILED, PENDING)
- `accountNumber` (optional): Filter by account number (source or destination)
- `startDate` (optional): Start date-time (ISO format: 2025-01-01T00:00:00)
- `endDate` (optional): End date-time (ISO format: 2025-01-31T23:59:59)

**Examples:**

Get all transactions:
```bash
curl http://localhost:8080/api/transactions
```

Get successful transactions:
```bash
curl "http://localhost:8080/api/transactions?status=SUCCESS"
```

Get transactions for specific account:
```bash
curl "http://localhost:8080/api/transactions?accountNumber=1234567890"
```

Get transactions within date range:
```bash
curl "http://localhost:8080/api/transactions?startDate=2025-01-01T00:00:00&endDate=2025-01-31T23:59:59"
```

Combined filters:
```bash
curl "http://localhost:8080/api/transactions?status=SUCCESS&accountNumber=1234567890&startDate=2025-01-15T00:00:00"
```

**Response:**
```json
[
  {
    "transactionId": 1,
    "transactionReference": "TXN1737028800123ABC",
    "sourceAccountNumber": "1234567890",
    "destinationAccountNumber": "0987654321",
    "amount": 10000.00,
    "transactionFee": 50.00,
    "billedAmount": 10050.00,
    "description": "Payment for services",
    "status": "SUCCESS",
    "statusMessage": "Transfer successful",
    "commissionWorthy": true,
    "commission": 10.00,
    "dateCreated": "2025-01-16T10:30:00",
    "dateProcessed": "2025-01-16T10:30:01"
  }
]
```


### 3. Get Daily Summary (Retrieve Produced Summary)

**IMPORTANT:** This endpoint ONLY retrieves summaries that have already been produced/generated. It does NOT automatically generate summaries on-demand.

**Endpoint:** `GET /api/summary`

**Query Parameters:**
- `date` (optional): Date in ISO format (YYYY-MM-DD). If not provided, uses today's date.

**Examples:**

Get today's summary (if it exists):
```bash
curl http://localhost:8080/api/summary
```

Get summary for specific date (if it exists):
```bash
curl "http://localhost:8080/api/summary?date=2025-01-15"
```

**Response (Success - Summary Exists):**
```json
{
  "summaryDate": "2025-01-15",
  "totalTransactions": 25,
  "successfulTransactions": 22,
  "failedTransactions": 3,
  "totalAmount": 250000.00,
  "totalFees": 1250.00,
  "totalCommissions": 250.00,
  "commissionWorthyCount": 22,
  "generatedDate": "2025-01-16T10:00:00"
}
```

**Response (404 - Summary Not Found):**
```json
{
  "error": "Summary not found",
  "message": "Summary not found for date: 2025-01-15. Use POST /api/summary/generate?date=2025-01-15 to generate it.",
  "date": "2025-01-15",
  "suggestion": "Use POST /api/summary/generate?date=2025-01-15 to generate the summary"
}
```

### 4. Produce/Generate Summary (Manual Generation)

Manually trigger summary production for any date. This creates/regenerates and saves the summary to the database.

**Endpoint:** `POST /api/summary/generate`

**Query Parameters:**
- `date` (optional): Date in ISO format (YYYY-MM-DD). If not provided, uses today's date.

**Example:**
```bash
curl -X POST "http://localhost:8080/api/summary/generate?date=2025-01-15"
```

**Response:**
```json
{
  "summaryDate": "2025-01-15",
  "totalTransactions": 25,
  "successfulTransactions": 22,
  "failedTransactions": 3,
  "totalAmount": 250000.00,
  "totalFees": 1250.00,
  "totalCommissions": 250.00,
  "commissionWorthyCount": 22,
  "generatedDate": "2025-01-16T15:30:00"
}
```

## How the Summary System Works

### Understanding "Produce" vs "Retrieve"

The requirement specifies two distinct operations:

1. **PRODUCE Summary (Create/Generate)**
   - Done by: Scheduled job at 11:30 PM daily
   - Also available via: `POST /api/summary/generate`
   - Action: Calculates statistics from transactions and SAVES to database
   - Result: Creates a new `TransactionSummary` record

2. **RETRIEVE Summary (Read)**
   - Done by: `GET /api/summary`
   - Action: Fetches already-produced summaries from database
   - Result: Returns existing summary or 404 if not found

### Workflow Example

**Day 1 (January 15):**
- Users make 50 transactions throughout the day
- At 11:30 PM: Scheduled job PRODUCES summary for January 15
- Summary is saved to database

**Day 2 (January 16):**
- User calls `GET /api/summary?date=2025-01-15`
- System RETRIEVES the pre-generated summary from database
- Returns the summary instantly (no calculation needed)

**Manually Generate Summary:**
- User calls `POST /api/summary/generate?date=2025-01-14`
- System PRODUCES summary for January 14 on-demand
- Summary is saved to database
- Future GET requests will retrieve this saved summary



### Commission Calculation Job

- **Schedule:** Runs daily at 11:00 PM
- **Cron Expression:** `0 0 23 * * ?`
- **Function:** Analyzes all successful transactions that haven't been processed yet and calculates their commissions
- **Commission Formula:** 20% of transaction fee
- **What it does:**
  1. Finds all successful transactions where `commissionWorthy = false`
  2. Calculates commission (20% of transaction fee)
  3. Updates `commission` field with calculated value
  4. Sets `commissionWorthy = true`

### Daily Summary Generation Job

- **Schedule:** Runs daily at 11:30 PM
- **Cron Expression:** `0 30 23 * * ?`
- **Function:** PRODUCES and SAVES the summary report for the previous day
- **What it does:**
  1. Calculates statistics for all transactions from yesterday
  2. Creates a `TransactionSummary` record in the database
  3. Saves the summary so it can be retrieved via GET endpoint
- **Important:** This job CREATES the summary proactively. The GET endpoint retrieves already-created summaries.

## Fee Calculation

### Transaction Fee
- **Formula:** 0.5% of transfer amount
- **Maximum:** 100 currency units
- **Examples:**
  - Transfer 1,000 → Fee = 5.00
  - Transfer 10,000 → Fee = 50.00
  - Transfer 50,000 → Fee = 100.00 (capped)

### Commission Calculation
- **Formula:** 20% of transaction fee
- **Applied to:** Only successful transactions
- **Examples:**
  - Fee 5.00 → Commission = 1.00
  - Fee 50.00 → Commission = 10.00
  - Fee 100.00 → Commission = 20.00

## Sample Test Accounts

The application initializes with 5 sample accounts:

| Account Number | Account Holder   | Initial Balance |
|---------------|------------------|-----------------|
| 1234567890    | John Doe         | 50,000.00       |
| 0987654321    | Jane Smith       | 75,000.00       |
| 1122334455    | Bob Johnson      | 30,000.00       |
| 5544332211    | Alice Williams   | 100,000.00      |
| 6677889900    | Charlie Brown    | 25,000.00       |

## Testing with cURL

### Complete Test Workflow

```bash
# 1. Transfer Money
curl -X POST http://localhost:8080/api/transactions/transfer \
  -H "Content-Type: application/json" \
  -d '{
    "sourceAccountNumber": "1234567890",
    "destinationAccountNumber": "0987654321",
    "amount": 5000.00,
    "description": "Test transfer"
  }'

# 2. Get All Transactions
curl http://localhost:8080/api/transactions

# 3. Get Successful Transactions
curl "http://localhost:8080/api/transactions?status=SUCCESS"

# 4. Try to Get Summary (Should fail if not generated)
curl http://localhost:8080/api/summary?date=2025-01-16

# 5. Produce/Generate Summary
curl -X POST "http://localhost:8080/api/summary/generate?date=2025-01-16"

# 6. Retrieve Summary (Should succeed now)
curl "http://localhost:8080/api/summary?date=2025-01-16"
```



## Database Schema

### Tables

1. **accounts** - Bank account information
2. **transactions** - Transfer transaction records
3. **transaction_summaries** - Daily transaction summaries



```




