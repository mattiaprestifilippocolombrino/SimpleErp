# SimpleERP

A full-stack Enterprise Resource Planning (ERP) application designed to manage clients, products, orders and business operations through a centralized web interface.

The project was developed to practice backend engineering, REST API design, database management and modern frontend development.

## Features

### Dashboard
- Overview of clients, products and orders.
- Summary of order values.
- Recent orders.

### Client Management
- Create, update and delete clients.
- Browse and search clients.
- Paginated results.

### Product Management
- Create, update and delete products.
- Manage SKU, price and stock quantity.
- Search products by name and SKU.
- Track product availability.

### Order Management
- Create orders with multiple products.
- Calculate order totals.
- Confirm and cancel orders.
- View order details and status.
- Paginated order list.

## Tech Stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot |
| Data access | Spring Data JPA, Hibernate |
| Database | PostgreSQL 17 |
| Frontend | Angular, TypeScript, SCSS |
| API | REST, HTTP, JSON |
| API documentation | Swagger / OpenAPI |
| Containerization | Docker, Docker Compose |
| Build tools | Maven, npm |

## Architecture

SimpleERP follows a **modular monolith architecture**.

The application is organized into distinct business modules, keeping responsibilities separated while maintaining a single backend application.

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
│   └── .env
│
└── README.md
```

### Backend

The backend exposes REST APIs and handles business logic, persistence and data validation.

Main business modules:
- Clients
- Products
- Orders

### Frontend

The Angular application provides the user interface and communicates with the backend through HTTP requests.

### Database

PostgreSQL stores application data. Spring Data JPA and Hibernate handle persistence and entity mapping.

## Getting Started

### Prerequisites

- Docker Desktop
- Docker Compose

No local Java, Node.js or PostgreSQL installation is required when running the complete application through Docker.

### Configuration

Create an `.env` file inside the `infrastructure` directory:

```dotenv
POSTGRES_DB=simpleerp
POSTGRES_USER=simpleerp
POSTGRES_PASSWORD=your_password
```

Use your own database password.

### Run the application

From the `infrastructure` directory, execute:

```bash
docker compose up --build -d
```

Docker Compose starts the following services:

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

To remove the database volume as well:

```bash
docker compose down -v
```

**Warning:** This command permanently deletes the data stored in the PostgreSQL Docker volume.

## API Documentation

The REST API documentation is available through Swagger UI:

http://localhost:8080/swagger-ui/index.html

Main API resources:

| Resource | Endpoint |
|---|---|
| Clients | `/api/clients` |
| Products | `/api/products` |
| Orders | `/api/orders` |

The API supports CRUD operations, pagination, filtering and order lifecycle management.

## Testing

The backend includes automated tests developed with JUnit and Mockito.

Run the backend tests with:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

## Future Improvements

Potential extensions include:
- Role-based access control and authentication.
- Advanced reporting and analytics.
- Inventory movement history.
- Automated integration tests.
- CI/CD pipeline.

## Author

Developed as a personal software engineering project to explore full-stack application development with Java, Spring Boot, Angular and PostgreSQL.