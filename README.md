# Enterprise Banking System

An independent portfolio demo of a RESTful banking API built with Java 17 and Spring Boot. This is a learning project and is not affiliated with or copied from any employer or financial institution.

## Features

- Create accounts and generate unique account numbers
- List accounts and retrieve an account by account number
- Deposit and withdraw funds
- Transfer funds between accounts
- Validate incoming requests
- Prevent withdrawals and transfers that exceed available balances
- Check that transfer accounts use the same currency
- Use database transactions for balance updates
- Return consistent API error responses
- Persist data with an in-memory H2 database

## Tech stack

Java 17 · Spring Boot 3.4 · Spring Web · Spring Data JPA · Hibernate · Bean Validation · H2 · Maven

## Run locally

Prerequisites: JDK 17+ and Maven 3.8+.

```bash
mvn spring-boot:run
```

The API starts at `http://localhost:8080`.

H2 console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:bankingdb`
- Username: `sa`
- Password: leave blank

## REST API

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/accounts` | Create an account |
| GET | `/api/v1/accounts` | List all accounts |
| GET | `/api/v1/accounts/{accountNumber}` | Get an account |
| POST | `/api/v1/accounts/{accountNumber}/deposit` | Deposit funds |
| POST | `/api/v1/accounts/{accountNumber}/withdraw` | Withdraw funds |
| POST | `/api/v1/accounts/{accountNumber}/transfer` | Transfer funds |

### Create an account

```http
POST /api/v1/accounts
Content-Type: application/json

{
  "customerName": "Alex Morgan",
  "openingBalance": 500.00,
  "currency": "USD"
}
```

### Deposit

```http
POST /api/v1/accounts/{accountNumber}/deposit
Content-Type: application/json

{ "amount": 100.00 }
```

### Withdraw

```http
POST /api/v1/accounts/{accountNumber}/withdraw
Content-Type: application/json

{ "amount": 50.00 }
```

### Transfer

```http
POST /api/v1/accounts/{sourceAccountNumber}/transfer
Content-Type: application/json

{
  "destinationAccountNumber": "UJ1234567890",
  "amount": 25.00
}
```

The destination account number above is illustrative. Use account numbers returned by the create-account endpoint.

## Project structure

```text
src/main/java/com/ujnc/banking
├── controller       # REST API endpoints
├── dto              # Request and response objects
├── exception        # Centralized API error handling
├── model            # JPA entities
├── repository       # Database access
└── service          # Banking business rules
```

## Next improvements

- Add unit and integration tests
- Add PostgreSQL configuration and database migrations
- Add Spring Security authentication and role-based authorization
- Add transaction history and audit logging
- Add an Angular or React user interface
- Add Docker and a GitHub Actions CI workflow
