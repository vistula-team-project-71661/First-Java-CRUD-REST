# First Java CRUD – REST API Extension

Vistula University · Team Project – IT

**Denys Rybka · Student ID 71661**

Project partner: Kateryna Kalyna · Student ID 72354

The application uses Spring Boot 4, Vaadin, Spring Data JPA and an in-memory H2 database. The Vaadin interface and the REST API share the same customer data. The application loads five demo customers at startup and resets the data when it restarts.

## Run locally

Install JDK 21 and point `JAVA_HOME` to it. Run the Maven wrapper from the repository root.

| Action | PowerShell | macOS/Linux |
|---|---|---|
| Start the app | `./mvnw.cmd spring-boot:run` | `sh ./mvnw spring-boot:run` |
| Run tests | `./mvnw.cmd test` | `sh ./mvnw test` |

Open [the Vaadin interface](http://localhost:8080/). The API accepts requests without authentication.

## Endpoints

| Method | Path | Result |
|---|---|---|
| GET | `/api/customers` | `200` with all customers |
| GET | `/api/customers?name=Jack` | `200` with case-insensitive matches in the first or last name |
| GET | `/api/customers/{id}` | `200` with one customer, `400` for an invalid ID, or `404` for a missing customer |
| POST | `/api/customers` | `201` with the created customer and a `Location` header, or `400` for invalid input |
| PUT | `/api/customers/{id}` | `200` with the updated customer, `400` for invalid input, or `404` for a missing customer |
| DELETE | `/api/customers/{id}` | `204` with an empty body, `400` for an invalid ID, or `404` for a missing customer |
| GET | `/api/info` | `200` with the student ID, application name, and version |

POST and PUT require JSON with a first name, a last name and a valid email address. Errors use `application/problem+json`.

## Example requests

```powershell
$api = 'http://localhost:8080/api/customers'
curl.exe -i "$api"
curl.exe -i "${api}?name=Jack"
curl.exe -i "$api/1"

$body = @{ firstName = 'John'; lastName = 'Doe'; email = 'john@example.com' } | ConvertTo-Json
$newCustomer = Invoke-RestMethod -Uri $api -Method Post -ContentType 'application/json' -Body $body

$body = @{ firstName = 'John'; lastName = 'Doe'; email = 'john.updated@example.com' } | ConvertTo-Json
Invoke-RestMethod -Uri "$api/$($newCustomer.id)" -Method Put -ContentType 'application/json' -Body $body
curl.exe -i -X DELETE "$api/$($newCustomer.id)"
curl.exe -i "$api/999999"
curl.exe -i "http://localhost:8080/api/info"
```

An example customer response:

```json
{"email":"jack.bauer@example.com","firstName":"Jack","id":1,"lastName":"Bauer"}
```

## Screenshots and collaboration

The [doc folder](doc/) contains screenshots captured from a local run.

- [Vaadin application](doc/rest-01-application.png)
- [List customers](doc/rest-02-get-customers.png) and [filter by name](doc/rest-03-name-filter.png)
- [Create](doc/rest-04-post-customer.png), [update](doc/rest-05-put-customer.png) and [delete](doc/rest-06-delete-customer.png)
- [404 error](doc/rest-07-not-found.png) and [application info](doc/rest-08-application-info.png)

The two statistics pull requests and the statistics screenshot will be added after the partner contributions are available.
