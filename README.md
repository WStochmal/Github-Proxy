
# GitHub Proxy API

Zadanie rekrutacyjne: prosty serwis proxy do GitHub API. Aplikacja zwraca listę repozytoriów użytkownika (bez forków) oraz dla każdego repo informacji o gałęziach i ostatnim SHA commita.

### Technologie
- Java 25
- Spring Boot 4
- Gradle (Kotlin DSL)
- WireMock (testy integracyjne)
- JUnit 5



### Endpoint
``` GET /api/github/users/{username}/repositories ```

Przykład sukces (200):
```json
[
  {
	"name": "repo-name",
	"ownerLogin": "owner",
	"branches": [
	  {"name":"main", "commitSha":"abc123"}
	]
  }
]
```

Przykład błąd (404):
```json
{
  "status": 404,
  "message": "Github user {username} not found"
}
```

### Testy
- Testy integracyjne używają WireMock (bez mocków aplikacyjnych).
- Konfiguracja testowa: `src/test/resources/application-test.properties` ustawia `github.api.url=http://localhost:8089`.

### Decyzje projektowe
- Użycie virtual threads do równoległego pobierania gałęzi dla każdego repozytorium w celu poprawy wydajności.
- Centralny `GlobalExceptionHandler` zwraca ujednolicony `ErrorDto` dla 404.

### Screenshots
Przykład poprawnego zapytania do API [Postman]
![Screenshot 2024-06-17 at 12 00 00](./doc/1.png)
Przykład błędnego zapytania do API (nieistniejący użytkownik) [Postman]
![Screenshot 2024-06-17 at 12 01 00](./doc/2.png)