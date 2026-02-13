## Toll Plaza Distance - Backend Assignment

Spring Boot application that exposes an API to determine toll plazas located between two Indian pincodes.

### Tech Stack

- **Language**: Java 17
- **Framework**: Spring Boot 3
- **Build Tool**: Maven
- **Database**: In-memory H2 (toll plazas loaded from CSV)

### How It Works

- **Input**: Source and destination pincodes.
- **Routing**:
  - The app uses a `RoutingClient` abstraction.
  - By default a `FakeRoutingClient` is used, which simulates a straight-line route between two coordinates derived from the pincodes (no external API keys required).
  - In a real deployment you can plug in a Mappls / Google Maps client that implements `RoutingClient`.
- **Toll plazas**:
  - Loaded from `src/main/resources/toll_plazas.csv` on startup.
  - CSV columns: `name, latitude, longitude`.
  - Data is stored in H2 via JPA; `saveAll` acts as an **upsert** by using `name` as primary key.
- **Detection logic**:
  - For the route polyline, each toll plaza is checked against route segments.
  - If the minimum distance from the toll to the route is within a configurable radius (currently **5 km**), it is considered “on the route”.
  - Distance from source is computed as the distance from the first point to the closest point along the route.
- **Caching**:
  - Responses are cached per `(sourcePincode, destinationPincode)` using Spring Cache (`@Cacheable` on the service).

### API Specification

- **Endpoint**: `POST /api/v1/toll-plazas`
- **Request Body**:

```json
{
  "sourcePincode": "110001",
  "destinationPincode": "560001"
}
```

- **Success Response**:

```json
{
  "route": {
    "sourcePincode": "110001",
    "destinationPincode": "560001",
    "distanceInKm": 2100
  },
  "tollPlazas": [
    {
      "name": "Toll Plaza 1",
      "latitude": 28.7041,
      "longitude": 77.1025,
      "distanceFromSource": 200
    }
  ]
}
```

- **Error Responses**:
  - Invalid pincodes (validation failure):

    ```json
    { "error": "Source pincode must be a valid 6-digit Indian pincode" }
    ```

  - Same source and destination:

    ```json
    { "error": "Source and destination pincodes cannot be the same" }
    ```

  - No toll plazas on the route:

    ```json
    {
      "route": {
        "sourcePincode": "110001",
        "destinationPincode": "560001",
        "distanceInKm": 2100
      },
      "tollPlazas": []
    }
    ```

### Running the Project

1. **Prerequisites**
   - Java 17+
   - Maven 3.9+ (or use `mvnw` if you add wrappers)

2. **Build**

```bash
mvn clean install
```

3. **Run**

```bash
mvn spring-boot:run
```

4. **Test in Postman**
   - URL: `http://localhost:8080/api/v1/toll-plazas`
   - Method: `POST`
   - Headers: `Content-Type: application/json`
   - Body:

   ```json
   {
     "sourcePincode": "560064",
     "destinationPincode": "411045"
   }
   ```

### TDD & Tests

- **Unit tests**:
  - `TollPlazaServiceImplTest` covers:
    - Same source and destination pincode.
    - No toll plazas along route.
    - Detection of toll plazas close to the route.
  - `TollPlazaControllerTest` covers:
    - Request validation errors.
    - Business error for same pincode.
    - Happy path with example response.
- Run tests:

```bash
mvn test
```

### Extending With Real Mappls Integration

- Implement a new class (e.g. `MapplsRoutingClient`) that implements `RoutingClient` and uses RestTemplate/WebClient to call Mappls directions APIs.
- Configure it as a Spring `@Component` or `@Service` and optionally use a Spring profile or property (`app.routing.provider`) to switch between fake and real clients.
- Keep the rest of the service and controller code unchanged (clean separation of concerns).

