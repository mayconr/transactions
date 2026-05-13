## General Project Information

The project requires Maven to be installed for dependency management and application execution.

The application uses an embedded H2 database configured to store data in the `/data` directory.

Database schema versioning and management are handled using Liquibase.

The project was developed using Java 21 and Spring Framework 4.

The adopted architecture follows the MVC pattern instead of a Hexagonal Architecture, considering the simplicity and reduced scope of the application.

---

## Implemented Features

The project implements the registration of transactions in USD, ensuring idempotency during transaction creation.

When retrieving transactions, it is possible to request the transaction amount converted into different currencies. Initially, only a subset of currencies was exposed, but the solution is easily expandable through the corresponding enum implementation.

The exchange rate source used by the application is:

https://fiscaldata.treasury.gov/datasets/treasury-reporting-rates-exchange/treasury-reporting-rates-of-exchange

Currently, a JSON file containing the exchange rates is loaded locally by the application, with the possibility of externalization in the future.

---

## Tests

The project includes integration tests that simulate API calls and database transaction execution.

Unit tests were also implemented to validate business rules and local application logic.

---

## How to Run

1. Download the project source code.
2. Resolve Maven dependencies.
3. Run the following command:

```bash
mvn spring-boot:run
```

4. After the application starts, access the Swagger documentation at:

http://localhost:8080/swagger-ui/index.html
```