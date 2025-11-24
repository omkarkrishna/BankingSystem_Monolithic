
---

# 🏦 Banking System – Monolithic Architecture

A Spring Boot + MongoDB Backend Application with Transaction Management & Unit Testing

---

## 📌 Overview

This project is a **Monolithic Banking System** built using **Spring Boot**, **Spring Data MongoDB**, and **RESTful Web Services**.
It provides core banking functionalities such as:

* Creating accounts
* Deposits & withdrawals
* Fund transfers
* Fetching account details
* Viewing transaction history

The application includes **input validation**, **custom exception handling**, and **unit + controller tests** achieving over **70% coverage**.

---

## 🧱 Architecture

```
Controller Layer  →  Service Layer  →  Repository Layer  →  MongoDB
                        |                 |
                   Validation       Exception Handling
```

---

## 📁 Project Structure

```
banking-system/
│── pom.xml
│── src/
│   ├── main/
│   │   ├── java/com/bankingsystem/
│   │   │   ├── main/BankingSystemMonolithicApplication.java
│   │   │   ├── controller/
│   │   │   │     └── AccountController.java
│   │   │   ├── service/
│   │   │   │     └── AccountService.java
│   │   │   ├── repository/
│   │   │   │     ├── AccountRepository.java
│   │   │   │     └── TransactionRepository.java
│   │   │   ├── model/
│   │   │   │     ├── Account.java
│   │   │   │     ├── Transaction.java
│   │   │   │     ├── CreateAccountRequest.java
│   │   │   │     ├── AmountRequest.java
│   │   │   │     └── TransferRequest.java
│   │   │   └── exception/
│   │   │         ├── AccountNotFoundException.java
│   │   │         ├── InvalidAmountException.java
│   │   │         ├── InsufficientBalanceException.java
│   │   │         └── GlobalExceptionHandler.java
│   │   └── resources/application.properties
│   │
│   ├── test/
│   │   ├── java/com/bankingsystem/service/AccountServiceTest.java
│   │   └── java/com/bankingsystem/controller/AccountControllerTest.java
```

---

## 🚀 Features

### ✔ Account Management

* Create a new account
* Retrieve account details

### ✔ Transaction Operations

* Deposit money
* Withdraw money
* Transfer funds between accounts

### ✔ Transaction History

* Fetch all transactions related to an account

### ✔ Validation

* Uses `spring-boot-starter-validation`
* Request models validated using annotations (`@NotBlank`, `@Positive`, etc.)

### ✔ Exception Handling

* Global exception handler with proper error responses
* Custom exceptions:

    * AccountNotFoundException
    * InvalidAmountException
    * InsufficientBalanceException

### ✔ Unit & Controller Testing

* Mockito-based service tests
* MockMvc controller tests
* Updated for Spring Boot 3.4+ (no deprecated APIs)

---

## 🗄 MongoDB Collections

### Account Document Example

```json
{
  "id": "123",
  "accountNumber": "RAV1234",
  "holderName": "Ravi",
  "balance": 1000.0,
  "status": "ACTIVE",
  "createdAt": "2025-01-01T12:00:00"
}
```

### Transaction Document Example

```json
{
  "id": "TXN-001",
  "transactionId": "TXN-173689000",
  "type": "DEPOSIT",
  "amount": 500.0,
  "sourceAccount": "RAV1234",
  "destinationAccount": null,
  "status": "SUCCESS",
  "timestamp": "2025-01-01T12:10:00"
}
```

---

## 🔗 REST API Endpoints

### Create Account

**POST** `/api/accounts`
Request:

```json
{ "holderName": "Ravi" }
```

### Get Account Details

**GET** `/api/accounts/{accountNumber}`

### Deposit

**PUT** `/api/accounts/{accountNumber}/deposit`
Request:

```json
{ "amount": 500 }
```

### Withdraw

**PUT** `/api/accounts/{accountNumber}/withdraw`
Request:

```json
{ "amount": 200 }
```

### Transfer

**POST** `/api/accounts/transfer`
Request:

```json
{
  "sourceAccountNumber": "RAV1234",
  "destinationAccountNumber": "RAM5678",
  "amount": 300
}
```

### Get Transactions

**GET** `/api/accounts/{accountNumber}/transactions`

---

## ⚙️ Technologies Used

* Java 17
* Spring Boot 3.4
* Spring Web
* Spring Data MongoDB
* Spring Validation
* MongoDB / MongoDB Atlas
* JUnit 5
* Mockito
* MockMvc
* Maven

---

## ▶️ How to Run

### 1. Configure MongoDB

Set your URI in `application.properties`:

```
spring.data.mongodb.uri=mongodb://localhost:27017/banking
```

### 2. Start the App

```
mvn spring-boot:run
```

---

## 🧪 Running Tests

```
mvn test
```

---

## 📘 Future Enhancements

* JWT-based authentication
* Pagination support for transactions
* Swagger API documentation
* Account deactivation and audit trails

---

## 👨‍💻 Developer

**D. Omkara Krishna**
Java Backend Developer • Spring Boot • MongoDB

---

