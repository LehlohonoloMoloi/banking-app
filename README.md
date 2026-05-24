# Java Banking System — Spring Boot

A Spring Boot REST API demonstrating six design patterns from the Java refresher:

| Pattern    | Where it lives                                              |
|------------|-------------------------------------------------------------|
| Strategy   | `strategy/` — `NoInterest`, `StandardInterest`, `PremiumInterest` |
| Observer   | `observer/` — `LowBalanceObserver`, `TransactionLoggerObserver` |
| Command    | `command/` — `DepositCommand`, `WithdrawCommand`, `TransferCommand` + `CommandManager` |
| Factory    | `factory/AccountFactory.java`                               |
| Facade     | `service/BankingService.java`                               |
| Template Method | `model/Account.java` → `validateWithdrawal()` hook    |

---

## Prerequisites

- Java 21+
- Maven 3.8+

---

## Run

```bash
mvn spring-boot:run
```

The app starts on **http://localhost:8080**

Demo accounts are seeded automatically on startup — check your console for the account numbers.

---

## H2 Console (inspect the database)

Visit **http://localhost:8080/h2-console**

```
JDBC URL:  jdbc:h2:mem:bankingdb
Username:  sa
Password:  (leave blank)
```

---

## API Endpoints

### Accounts

| Method | URL                              | Description              |
|--------|----------------------------------|--------------------------|
| POST   | `/api/accounts`                  | Create account           |
| GET    | `/api/accounts`                  | List all accounts        |
| GET    | `/api/accounts/{accNum}`         | Get account + history    |
| GET    | `/api/accounts/{accNum}/summary` | Transaction summary      |

### Transactions

| Method | URL                               | Description              |
|--------|-----------------------------------|--------------------------|
| POST   | `/api/accounts/{accNum}/deposit`  | Deposit                  |
| POST   | `/api/accounts/{accNum}/withdraw` | Withdraw                 |
| POST   | `/api/accounts/{accNum}/transfer` | Transfer to another acc  |
| POST   | `/api/accounts/undo`              | Undo last transaction    |
| POST   | `/api/accounts/apply-interest`    | Apply interest to all    |

---

## Example requests (curl)

```bash
# Create a cheque account
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"ownerName":"Sire","initialDeposit":5000,"accountType":"CHEQUE"}'

# Deposit
curl -X POST http://localhost:8080/api/accounts/CHQ-1000/deposit \
  -H "Content-Type: application/json" \
  -d '{"amount":1000,"description":"Salary"}'

# Transfer
curl -X POST http://localhost:8080/api/accounts/CHQ-1000/transfer \
  -H "Content-Type: application/json" \
  -d '{"toAccountNumber":"SAV-1002","amount":500}'

# Undo last transaction
curl -X POST http://localhost:8080/api/accounts/undo

# Apply interest to all accounts
curl -X POST http://localhost:8080/api/accounts/apply-interest

# Transaction summary (Streams)
curl http://localhost:8080/api/accounts/CHQ-1000/summary
```

---

## Account types

| Type              | Interest              | Min balance |
|-------------------|-----------------------|-------------|
| `CHEQUE`          | None                  | None        |
| `SAVINGS`         | 3.5% p.a.             | R100        |
| `PREMIUM_SAVINGS` | 7.2% p.a. (R10k+)     | R100        |

---

## Tests

```bash
mvn test
```
