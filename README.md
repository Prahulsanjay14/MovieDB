# MovieDB

A small Java REST API for maintaining a film catalogue. Search by title or director, page through results, and create, update or delete a movie. The included browser client calls the same endpoints you can use in Postman or curl.

**Java 17+ · Spring Boot 3.5 · Spring Data JPA · H2 · JUnit 5 · MockMvc**

## Run locally

Install a JDK (17 or 21) and Maven 3.9. Open a terminal in the folder containing `pom.xml`. Maven downloads dependencies on the first build.

```sh
mvn clean package
java -jar target/moviedb-1.0.0.jar
```

Open [the catalogue](http://127.0.0.1:8080) or [the JSON API](http://127.0.0.1:8080/api/movies). For development, `mvn spring-boot:run` also works.

The first run starts with an empty database. Select **Load sample movies** to add three fictional films, or add your own. Edit a rating, search by director, and restart from the same working directory to check persistence. **Edit** also opens the delete option.

## API

| Method | Path | Success |
| --- | --- | --- |
| GET | `/api/movies?q=blue&page=0&size=12` | 200 with a page of movies |
| GET | `/api/movies/{id}` | 200 with one movie |
| POST | `/api/movies` | 201 with the movie and a Location header |
| PUT | `/api/movies/{id}` | 200 with the replaced movie |
| DELETE | `/api/movies/{id}` | 204 with no response body |

Use `Content-Type: application/json` for POST and PUT. Both accept all five fields. The server generates the ID. The request format is also in [examples/movie.json](examples/movie.json).

```json
{
  "title": "Blue Hour",
  "director": "Anu Das",
  "genre": "Drama",
  "releaseYear": 2024,
  "rating": 8.4
}
```

Try these commands from the project root. On Windows PowerShell use `curl.exe` for curl commands.

```sh
curl -i -H "Content-Type: application/json" --data-binary "@examples/movie.json" http://127.0.0.1:8080/api/movies
curl "http://127.0.0.1:8080/api/movies?q=blue&page=0&size=5"
```

The list response contains `items`, `page`, `size`, `totalItems` and `totalPages`. Search matches a case-insensitive substring in either title or director. Results use descending ID order. Page numbers begin at 0, size is 1–100 and the default size is 12.

| Input | Rule |
| --- | --- |
| Title, director, genre | Required, nonblank, up to 150, 100 and 60 characters respectively |
| Release year | Integer from 1888 to 2100 |
| Rating | 0 to 10 with up to one decimal place |

Invalid input returns HTTP 400. Missing movie IDs return HTTP 404. Validation responses use problem details and include an `errors` map for invalid movie fields. For example, an empty title yields `"errors": {"title": "must not be blank"}`.

## Design and storage

- `MovieController` maps HTTP operations to `MovieService`. The service manages transactions and maps JPA entities into response DTOs.
- `MovieRequest` validates the write contract. `MovieResponse` and `MoviePage` keep persistence details out of the JSON response.
- `MovieRepository` uses Spring Data JPA with file-backed H2. The default file is `data/movies.mv.db`. Run one application process per file. Local data is ignored by Git.
- `src/main/resources/static` contains the catalogue UI. It needs no separate JavaScript build.

The app binds to `127.0.0.1:8080` by default. Environment variables `HOST`, `PORT`, `MOVIEDB_URL` (H2 JDBC URL) and `MOVIEDB_PASSWORD` override local settings. This is a single-user development app with unauthenticated write endpoints. Keep it on localhost unless you add access controls. The H2 web console is disabled.

## Tests

```sh
mvn test
```

Six MockMvc integration tests cover persistence, reading by ID, search and pagination, replacement, deletion and missing IDs, and invalid payloads. Tests use an isolated in-memory database. The GitHub Actions workflow runs the same suite with JDK 21.
