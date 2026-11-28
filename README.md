# Java Streams REST API

A Spring Boot 3 REST API for practicing CRUD operations and Java Streams. Products are stored in memory, so changes reset when the application restarts. The API starts with six sample products.

## Requirements

- Java 17 or later
- Maven 3.6.3 or later

## Run

```shell
mvn spring-boot:run
```

The server listens on `http://localhost:8080`. Run the tests with `mvn test`.

## Endpoints

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/products` | List products; supports `category`, `minPrice`, `maxPrice`, `sortBy` (`id`, `name`, `category`, `price`) and `direction` (`asc`, `desc`) |
| `GET` | `/api/products/{id}` | Get one product |
| `POST` | `/api/products` | Create a product |
| `PUT` | `/api/products/{id}` | Replace a product |
| `DELETE` | `/api/products/{id}` | Delete a product |
| `GET` | `/api/products/categories` | List distinct categories |
| `GET` | `/api/products/analytics` | Return product count, average price, category counts and highest-priced product |

Product request bodies require a non-blank `name`, non-blank `category`, and positive `price`:

```json
{
  "name": "Mechanical Keyboard",
  "category": "Electronics",
  "price": 79.99
}
```

Example requests:

```shell
curl "http://localhost:8080/api/products?category=Electronics&minPrice=100&sortBy=price&direction=desc"
curl "http://localhost:8080/api/products/analytics"
curl -X POST http://localhost:8080/api/products -H "Content-Type: application/json" -d "{\"name\":\"Notebook\",\"category\":\"Office\",\"price\":5.50}"
```

## Streams demonstrated

- `filter` and `sorted` apply query filters and ordering in the product list endpoint.
- `map`, `distinct` and `sorted` produce the categories endpoint.
- `reduce` calculates the average price; `groupingBy` and `counting` build category totals; `max` finds the highest-priced product in analytics.
