# MyLibrary

A microservices-based library management system where **authors can publish books** and **students can read them**. Events such as book creation and student interactions are propagated via **Kafka**. The project leverages modern backend technologies for scalability, modularity, and security.

---

## Table of Contents

* [Features](#features)
* [Architecture](#architecture)
* [Tech Stack](#tech-stack)
* [Getting Started](#getting-started)
* [Configuration](#configuration)
* [Database & Migrations](#database--migrations)
* [Build & Run](#build--run)
* [API Endpoints](#api-endpoints)
* [Testing](#testing)
* [Docker](#docker)
* [Deployment](#deployment)
* [Best Practices](#best-practices)
* [FAQ](#faq)
* [Roadmap](#roadmap)
* [Contributing](#contributing)
* [License](#license)
* [Contact](#contact)

---

## Features

* Author can create and manage books.
* Students can borrow/read books.
* Kafka-based event-driven communication between services.
* JWT-based authentication and authorization.
* Microservices architecture for modular development.
* Containerized with Docker for easy deployment.

## Architecture

High-level overview:

```
[Student Service]     [Author Service]
        │                   │
        └───────▶ [Kafka Broker] ◀───────┘
                        │
                 [PostgreSQL Database]
```

Repository structure:

```
<root>
 ├─ author-service/
 ├─ student-service/
 ├─ common/
 ├─ docker/
 ├─ scripts/
 └─ README.md
```

## Tech Stack

* Java 17+
* Spring Boot 3.x
* PostgreSQL
* Apache Kafka
* Gradle
* MapStruct, Lombok
* JUnit 5, Mockito
* Docker

## Getting Started

### Prerequisites

* Java 17+
* Gradle
* Docker
* PostgreSQL

### Setup Steps

1. Clone the repository:

   ```bash
   git clone https://github.com/raufbyrmv8/mylibrary.git && cd mylibrary
   ```
2. Configure environment variables (see [Configuration](#configuration)).
3. Run PostgreSQL (Docker example):

   ```bash
   docker run -d --name mylibrary-db -e POSTGRES_USER=admin -e POSTGRES_PASSWORD=admin -e POSTGRES_DB=mylibrary -p 5432:5432 postgres:16
   ```
4. Run Kafka (Docker Compose example):

   ```bash
   docker compose -f docker/kafka-compose.yml up -d
   ```
5. Start the application:

   ```bash
   ./gradlew bootRun
   ```

## Configuration

| Key                          | Example                                      | Description           |
| ---------------------------- | -------------------------------------------- | --------------------- |
| `SPRING_DATASOURCE_URL`      | `jdbc:postgresql://localhost:5432/mylibrary` | PostgreSQL connection |
| `SPRING_DATASOURCE_USERNAME` | `admin`                                      | Database user         |
| `SPRING_DATASOURCE_PASSWORD` | `admin`                                      | Database password     |
| `SERVER_PORT`                | `8080`                                       | Application port      |
| `KAFKA_BOOTSTRAP_SERVERS`    | `localhost:9092`                             | Kafka broker address  |
| `JWT_SECRET`                 | `randomSecretKey`                            | Secret key for JWT    |

## Database & Migrations

* Flyway migrations are stored in `src/main/resources/db/migration`.
* Run migrations:

  ```bash
  ./gradlew flywayMigrate
  ```

## Build & Run

* Build the JAR:

  ```bash
  ./gradlew clean build -x test
  java -jar build/libs/mylibrary-0.0.1-SNAPSHOT.jar
  ```
* Run with profiles (`dev`, `prod`):

  ```bash
  ./gradlew bootRun --args='--spring.profiles.active=dev'
  ```

## API Endpoints

Example endpoints:

| Method | Path                           | Description            |
| ------ | ------------------------------ | ---------------------- |
| `POST` | `/api/v1/authors`              | Create a new author    |
| `POST` | `/api/v1/books`                | Create a new book      |
| `GET`  | `/api/v1/books/{id}`           | Get book details       |
| `POST` | `/api/v1/students/{id}/borrow` | Student borrows a book |

> API documentation with Swagger will be added soon.

## Testing

Run tests:

```bash
./gradlew test
```

## Docker

Build Docker image:

```bash
docker build -t mylibrary:latest .
```

Run container:

```bash
docker run -d --name mylibrary -p 8080:8080 mylibrary:latest
```

## Deployment

* Uses Gradle build and Docker for deployment.
* CI/CD pipeline can be integrated with GitHub Actions.

## Best Practices

* Centralized exception handling with `@ControllerAdvice`.
* DTO to Entity mapping via MapStruct.
* Logging with SLF4J and Lombok annotations.

## FAQ

* **DB connection refused** → Check credentials and ensure DB is running.
* **Kafka not reachable** → Verify Kafka is running on `localhost:9092`.
* **JWT invalid signature** → Ensure the correct `JWT_SECRET` is set.

## Roadmap

* [ ] Add Swagger/OpenAPI documentation.
* [ ] Implement student notifications via Kafka.
* [ ] Add monitoring with Prometheus & Grafana.

## Contributing

1. Fork the project and create a branch (`feature/xyz`).
2. Commit changes with conventional commit messages.
3. Open a Pull Request.

## License

This project is licensed under the MIT License.

## Contact

* **Author:** Rauf Bayramov
* **Email:** [raufbayramov036@gmail.com](mailto:raufbayramov036@gmail.com)
* **LinkedIn:** [linkedin.com/in/rauf-bayramov](https://www.linkedin.com/in/rauf-bayramov/)
* **GitHub:** [raufbyrmv8](https://github.com/raufbyrmv8)
