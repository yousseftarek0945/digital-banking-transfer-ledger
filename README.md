# Digital Banking Transfer Ledger Platform

## Overview

Digital Banking Transfer Ledger Platform is a backend banking system developed using Spring Boot.

The platform provides core digital banking operations including customer management, account management, deposits, beneficiary management, and secure money transfers with ledger tracking and audit capabilities.

The system was developed as part of the QNB internship backend development project.

---

# Architecture

The application follows a layered architecture based on Spring Boot best practices.

## Architecture Layers

### Controller Layer

Responsible for:

* Receiving HTTP requests
* Validating incoming requests
* Returning API responses

### Service Layer

Responsible for:

* Business logic execution
* Transaction processing
* Validation rules
* Transfer state transitions

### Repository Layer

Responsible for:

* Database communication
* CRUD operations using Spring Data JPA

### Entity Layer

Responsible for:

* Database table mapping
* Domain models

### DTO Layer

Responsible for:

* Request and response data transfer
* Separating API contracts from database entities

---

# System Modules

## Customer Module

Handles:

* Customer creation
* Customer retrieval

---

## Account Module

Handles:

* Account creation
* Retrieving customer accounts
* Account balance inquiry

---

## Transfer Module

Handles:

* Creating transfers
* Transfer approval
* Transfer rejection
* Transfer reversal
* Transfer history retrieval

Features:

* Idempotency protection
* Transfer validation
* Ledger generation
* Audit logging

---

## Deposit Module

Handles:

* Creating deposits
* Updating account balances

---

## Beneficiary Module

Handles:

* Creating beneficiaries
* Retrieving customer beneficiaries

---

# Technologies

## Backend

* Java
* Spring Boot
* Spring Data JPA
* Hibernate
* Maven

## Database

* PostgreSQL
* Flyway Database Migration

## Documentation

* OpenAPI
* Swagger UI

## Deployment

* Docker
* Docker Compose

---

# Database Design

The main entities are:

* Customer
* Account
* Transfer
* Ledger Entry
* Deposit
* Beneficiary
* System User
* Audit Record
* Idempotency Record
* Transfer Limit

Database migrations are managed using Flyway.

Migration location:

```
src/main/resources/db/migration
```

---

# Running the Application

## Requirements

Install:

* Java 17+
* Maven
* Docker

## Running Database

Start PostgreSQL using Docker Compose:

```bash
docker compose up -d
```

## Running Application

Using Maven:

```bash
mvn spring-boot:run
```

---

# API Documentation

Swagger UI is available at:

```
http://localhost:8080/swagger-ui/index.html
```

The API documentation includes:

* Customer APIs
* Account APIs
* Transfer APIs
* Deposit APIs
* Beneficiary APIs

---

# Transfer Workflow

A transfer follows this lifecycle:

```
PENDING
   |
   v
APPROVED
   |
   v
COMPLETED
```

Other possible states:

```
PENDING --> REJECTED

PENDING --> FAILED

APPROVED --> FAILED
```

---

# Idempotency

Transfer creation supports idempotency protection.

Each transfer request requires:

```
Idempotency-Key
```

The system prevents duplicate transfer processing when the same key is reused.

---

# Testing

The project contains:

* Unit tests
* Integration tests

Run tests using:

```bash
mvn test
```

test results:
Tests run: 12
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS





---

# Assumptions

* Each customer can own multiple accounts.
* Transfers are performed using registered beneficiaries.
* Transfer limits are configured as system-level rules.
* Audit records support multiple entity types.
* Idempotency keys are unique per transfer request.

---

# Known Limitations

* Authentication and authorization can be extended with full security integration.
* No external banking network integration is implemented.
* Notification services such as SMS/email are not included.
* Multi-currency exchange functionality is not implemented.

---

# Project Structure

```
src/main/java
│
├── customer
├── account
├── transfer
├── deposit
├── beneficiary
├── ledger
├── audit
├── systemuser
├── idempotency
└── common
```

---

# Future Improvements

Possible enhancements:

* JWT-based authentication
* Role-based access control
* External payment gateway integration
* Transaction monitoring dashboard
* Advanced reporting
