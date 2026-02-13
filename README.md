# Land Routing Service (Spring Boot)

Spring Boot service that calculates a land route between two countries using `cca3` country codes and border data.

## Requirements
- Java 21
- Maven 3.9+
- Lombok (configured via Maven dependency)

## Build
```bash
mvn clean verify
```

## Run
```bash
mvn spring-boot:run
```

Service default URL: `http://localhost:8080`

## API
### Route lookup
```http
GET /routing/{origin}/{destination}
```

Example:
```bash
curl http://localhost:8080/routing/CZE/ITA
```

Response:
```json
{
  "route": ["CZE", "AUT", "ITA"]
}
```

If no land route exists, returns `HTTP 404`.

## Data source
Default dataset URL:
`https://raw.githubusercontent.com/mledoze/countries/master/countries.json`

Override with:
```yaml
routing:
  countries:
    url: <custom-url>
```

## Architecture
- `api`: REST controller + error handling
- `application`: `RoutingService` orchestration and validation
- `domain`: graph model + route-finding logic
- `infrastructure`: remote JSON fetch and graph construction

## Algorithm
Implemented strategy:
- `BidirectionalBreadthFirstRouteFinder` (shortest path on an unweighted graph with two-ended search)

## Tests
Run all tests:
```bash
mvn test
```
