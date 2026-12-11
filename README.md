# microservices-shop

A small online shop built as a set of Spring Boot microservices. The project was created to learn microservice architecture: service-to-service communication, an API gateway, database-per-service and containerization.

## Services

| Service            | Port | Responsibility                                                  |
|--------------------|------|-----------------------------------------------------------------|
| `gateway-service`  | 8080 | Single entry point, routing, request logging, aggregated Swagger |
| `products-service` | 8082 | Product catalog, filtering, pagination, stock reservation        |
| `orders-service`   | 8083 | Creating and cancelling orders, calls products-service           |

Each service has its own database (`products`, `orders`) inside one PostgreSQL container. Only the gateway is exposed outside the Docker network.

## Tech stack

- Java 21, Spring Boot
- Spring Cloud Gateway
- PostgreSQL 16
- Docker, Docker Compose

## Architecture

```mermaid
flowchart LR
    Client([Client / browser])

    subgraph Compose[Docker Compose]
        Gateway["gateway-service<br/>:8080"]
        Products["products-service<br/>:8082"]
        Orders["orders-service<br/>:8083"]
        subgraph PG["PostgreSQL 16"]
            ProductsDB[(products)]
            OrdersDB[(orders)]
        end
    end

    Client -->|"HTTP :8080"| Gateway
    Gateway -->|"/api/products/**"| Products
    Gateway -->|"/api/orders/**"| Orders
    Orders -->|"REST: fetch products,<br/>reserve / release stock"| Products
    Products -->|JDBC| ProductsDB
    Orders -->|JDBC| OrdersDB
```

## Requirements

- Docker with Docker Compose

## Running the application

1. Clone the repository and navigate to the root folder.
2. Build and start all services:
   ```bash
   docker compose up --build
   ```
3. Wait until all containers are healthy (the first build may take a few minutes).
4. The application is available at `http://localhost:8080`.

To stop everything:

```bash
docker compose down
```

To also remove the database volume:

```bash
docker compose down -v
```

## API documentation

Swagger UI (both services in one place): `http://localhost:8080/swagger-ui.html`

Example endpoints through the gateway:

- `GET  /api/products` – paginated list with filters (`name`, `minPrice`, `maxPrice`)
- `POST /api/products` – create a product
- `POST /api/orders` – create an order (reserves stock in products-service)
- `POST /api/orders/{id}/cancel` – cancel an order and release stock