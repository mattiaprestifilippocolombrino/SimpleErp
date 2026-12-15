# SimpleERP

**A full-stack ERP management system built with Java, Spring Boot, Angular and PostgreSQL.**

SimpleERP is a web application designed to simplify business management by providing a centralized platform for managing clients, products, inventory and orders.

The project follows a **modular monolith architecture**, with a RESTful backend and a responsive Angular frontend.

## Screenshots

### Dashboard
An overview of business activity, including clients, products, orders and recent transactions.

![Dashboard](doc/dashboard.png)

### Client Management
Manage business clients, search records and perform CRUD operations.

![Clients](doc/clienti.png)

### Product Management
Manage the product catalog, SKUs, prices, stock quantities and availability.

![Products](doc/prodotti.png)

### Order Management
Create and manage orders, add multiple products, view order details and manage order status.

![Orders](doc/ordini.png)

## Features

- **Dashboard:** business overview and recent orders.
- **Client Management:** create, update, delete and search clients.
- **Product Management:** manage products, SKUs, prices and stock.
- **Order Management:** create orders with multiple items, calculate totals, confirm and cancel orders.
- **Pagination and Filtering:** navigate and search through business records.
- **Centralized Error Handling:** consistent backend and frontend error management.
- **API Documentation:** interactive REST API documentation with Swagger.

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL 17 |
| Frontend | Angular, TypeScript, SCSS |
| API | REST, JSON |
| Documentation | Swagger / OpenAPI |
| Containerization | Docker, Docker Compose |
| Build | Maven, npm |

## Architecture

SimpleERP uses a modular monolith architecture. Business responsibilities are separated into independent modules within a single Spring Boot application.

```text
                 Angular Frontend
                        |
                     REST API
                        |
                 Spring Boot Backend
                        |
             +----------+----------+
             |          |          |
           Clients   Products    Orders
             |          |          |
             +----------+----------+
                        |
                    PostgreSQL
```

### Project Structure

```text
simpleErp/
│
├── backend/
│   └── SimpleErp/
│       ├── src/
│       ├── Dockerfile
│       └── pom.xml
│
├── frontend/
│   ├── src/
│   ├── Dockerfile
│   └── nginx.conf
│
├── infrastructure/
│   ├── docker-compose.yml
│   ├── .env
│   └── .env.example
│
├── doc/
│   ├── dashboard.png
│   ├── clienti.png
│   ├── prodotti.png
│   └── ordini.png
│
└── README.md
```

## Getting Started

### Prerequisites

- Docker Desktop
- Docker Compose

No local Java, Node.js or PostgreSQL installation is required to run the complete application using Docker.

### Configuration

Create an `.env` file inside the `infrastructure` directory:

```dotenv
POSTGRES_DB=simpleerp
POSTGRES_USER=simpleerp
POSTGRES_PASSWORD=your_password
```

You can use `.env.example` as a starting point.

### Run the application

Open a terminal in the `infrastructure` directory and execute:

```bash
docker compose up --build -d
```

Docker Compose builds and starts the frontend, backend and database.

### Application URLs

| Service | URL |
|---|---|
| Frontend | http://localhost:4200 |
| Backend | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| PostgreSQL | localhost:5432 |

### Stop the application

```bash
docker compose down
```

To remove containers and the database volume:

```bash
docker compose down -v
```

**Warning:** Removing the volume permanently deletes the stored database data.

## REST API

The backend exposes REST endpoints for the main business resources.

| Resource | Base Endpoint |
|---|---|
| Clients | `/api/clients` |
| Products | `/api/products` |
| Orders | `/api/orders` |

The API supports CRUD operations, pagination, filtering and order lifecycle management.

Interactive API documentation is available through Swagger UI.

## Testing

The backend includes automated tests developed with JUnit and Mockito.

Run the backend tests from the `backend/SimpleErp` directory:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

## Future Improvements

Potential extensions:

- Authentication and role-based authorization.
- Advanced reporting and analytics.
- Inventory movement history.
- CI/CD automation.
- Cloud deployment.

## Author

Developed as a personal software engineering project to practice backend development, REST API design, database management and full-stack application development.