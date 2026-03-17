# Raro Hardwares

![Java](https://img.shields.io/badge/Java-21-black?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?style=flat-square)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-336791?style=flat-square)
![JWT](https://img.shields.io/badge/Auth-JWT-orange?style=flat-square)
![Tests](https://img.shields.io/badge/Tests-138%20passing-success?style=flat-square)

Corporate inventory management REST API built with Java and Spring Boot. The project covers the full hardware lifecycle: registration, allocation, shipment, return, demand forecasting, and minimum stock monitoring.

This system was developed as a team final project at Raro Academy, with a strong focus on clean architecture, business rules, security, maintainability, and delivery quality.

## Project Overview

Distributed operations need visibility over hardware purchasing, shipment, return, and replenishment. This API centralizes that process by providing:

- user management with authentication and password recovery
- employee management with address enrichment through ViaCEP
- hardware type and physical asset registration by serial number
- movement, shipment, and receiving workflows
- inventory demand forecasting and low-stock notifications
- operational statistics to support decision-making

## Technical Highlights

- MVC-based architecture with clear separation between controller, service, repository, and domain layers
- JWT authentication and route protection with Spring Security
- external integration with ViaCEP (OpenFeign)
- email notifications for account activation, password recovery, and inventory alerts
- sensitive configuration externalized through environment variables
- input validation and global exception handling
- interactive API documentation with Swagger/OpenAPI
- automated test suite with JUnit 5, Mockito, and H2-based test context

## My Contributions

My work was centered on hardware and inventory modules, combining implementation, architecture ownership, and technical coordination across the team.

- designed and implemented hardware lifecycle flows, including availability and serial traceability
- implemented inventory logic for movement, shipment, return, and replenishment prediction
- structured critical service and repository contracts for consistency across modules
- coordinated a significant part of technical execution across team members
- helped define and enforce architectural standards used throughout the project
- supported pull request reviews, delivery alignment, and integration consistency
- contributed to exception handling improvements and test coverage maintenance

## Technical Leadership and Architecture Responsibilities

- aligned development standards across contributors (API contracts, naming, and module boundaries)
- supported task distribution and follow-up for high-priority deliverables
- guided architectural decisions focused on maintainability and scalability
- validated cross-module integration to prevent domain conflicts and regressions

## Features

### Users

- account registration with token confirmation
- login with JWT issuance
- password recovery and reset
- profile and password updates

### Employees

- employee registration and querying
- admission, termination, and reactivation control
- address integration via ZIP code lookup

### Hardware

- hardware registration with unique serial number
- hardware type management and minimum stock definition
- serial search and availability listing

### Movements and Inventory

- hardware request registration
- shipment, return, and receiving control
- shipping-time estimation by region
- consumption, restock, and defect-rate statistics
- automatic notification when stock requires replenishment

## Stack

- Java 21
- Spring Boot 3.5
- Spring Web
- Spring Data JPA
- Spring Security
- OpenFeign
- PostgreSQL
- Spring Mail
- Springdoc OpenAPI
- Lombok
- JUnit 5
- Mockito
- Maven

## Project Architecture

```text
br.com.raroacademy.rarohardwares
├── client          # External integrations (ViaCEP)
├── config          # Security, scheduler, and application configuration
├── controller      # REST endpoints
├── domain          # Entities, DTOs, and mappers
├── exception       # Domain exceptions and global handlers
├── repository      # Data access layer (Spring Data JPA)
└── service         # Business rules and orchestration
```

## Key Endpoints

```text
POST   /user/create
POST   /user/login
POST   /user/forgot-password
POST   /employees
GET    /employees
POST   /api/hardwares
GET    /api/hardwares
POST   /hardware-movement
GET    /inventory-manager/stock
GET    /inventory-manager/statistics/{id_type}
```

## API Documentation

With the application running:

- Swagger UI: `http://localhost:8080/swagger.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Data Model

![ER Diagram](Trabalho-Final-Diagrama-MER.jpg)

## Running Locally

### Prerequisites

- Java 21
- PostgreSQL
- Maven 3.9+ or the included Maven Wrapper

### 1. Clone repository

```bash
git clone https://github.com/your-user/raro-academy-final-project.git
cd raro-academy-final-project
```

### 2. Configure database

Create a PostgreSQL database and define environment variables before starting the application.

### 3. Define environment variables

```bash
DB_URL=jdbc:postgresql://localhost:5432/postgres?currentSchema=public
DB_USERNAME=postgres
DB_PASSWORD=postgres
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email
MAIL_PASSWORD=your-app-password
JWT_SECRET=at-least-32-characters-secret-key
```

### 4. Start application

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## Tests

Run automated tests:

```bash
./mvnw test
```

Windows:

```powershell
.\mvnw.cmd test
```

Tests run with H2 in-memory configuration and do not require a local PostgreSQL instance.

## Validated Technical Outcomes

- Maven Wrapper-based build execution
- 138 tests passing
- Spring context validated with H2 for isolated test runs
- sensitive settings externalized through environment variables
- repository and inventory consistency fixes applied after branch integration

## Project Context

Academic team project developed as the final Java track assignment at Raro Academy, focused on real-world backend engineering practices and collaborative delivery.