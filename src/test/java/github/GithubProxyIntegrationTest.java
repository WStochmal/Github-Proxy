package github;

import com.github.tomakehurst.wiremock.WireMockServer;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        classes = github.GithubProxyApplication.class)
@ActiveProfiles("test")
class GithubProxyIntegrationTest {

    private static WireMockServer wireMockServer;
    private static final int PORT = 8089;

    private RestClient restClient;

    @LocalServerPort
    int appPort;

    @BeforeAll
    static void setup() {
         wireMockServer = new WireMockServer(PORT);
         wireMockServer.start();
    }

    @BeforeEach
    void init() {
        wireMockServer.resetAll();
        restClient = RestClient.builder()
                .baseUrl("http://localhost:" + appPort)
                .build();
    }

    @AfterEach
    void resetWireMockServer() {
        wireMockServer.resetAll();
    }
    @AfterAll
    static void tearDown() {
        wireMockServer.stop();
    }


    @Test
    void shouldReturn404WhenUserNotFound() {
        // GIVEN
        String username = "nonexistentuser";
        wireMockServer.stubFor(get(
                urlEqualTo("/users/" + username + "/repos"))
                .willReturn(aResponse()
                        .withStatus(404)));

        // WHEN
        ResponseEntity<ErrorDto> response = restClient.get()
                .uri("/api/github/users/" + username + "/repositories")
                .retrieve()
                .onStatus(status -> status.value() == 404, (req, res) -> {})
                .toEntity(ErrorDto.class);

        // THEN
        assertEquals(404, response.getStatusCode().value());
        ErrorDto body = response.getBody();

        assertNotNull(body);
        assertEquals(404, body.status());

        assertEquals("Github user " + username + " not found", body.message());

    }

    @Test
    void shouldReturnRepositoriesExcludingForksWithBranches() {
        // GIVEN
        String username = "wojciech";

        String repositoryJson = """
            [
                {
                    "name": "project-1",
                    "owner": { "login": "wojciech" },
                    "fork": false
                },
                {
                    "name": "project-2",
                    "owner": { "login": "wojciech" },
                    "fork": true
                }
            ]
            """;
        String branchesJson = """
            [
                {
                    "name": "main",
                    "commit": { "sha": "aaa987bbb" }
                }
            ]
            """;

        wireMockServer.stubFor(get(urlEqualTo("/users/" + username + "/repos"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(repositoryJson)));

        wireMockServer.stubFor(get(urlEqualTo("/repos/" + username + "/project-1/branches"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody(branchesJson)));

        // WHEN
        ResponseEntity<RepositoryResponseDto[]> response = restClient.get()
                .uri("/api/github/users/" + username + "/repositories")
                .retrieve()
                .toEntity(RepositoryResponseDto[].class);

        // THEN
        assertEquals(200, response.getStatusCode().value());
        RepositoryResponseDto[] body = response.getBody();

        assertNotNull(body);
        // Expected 1 repository, because project-2 is a fork and should be excluded
        assertEquals(1, body.length);

        // Verify output data structure (RepositoryResponseDto)
        assertEquals("project-1", body[0].repositoryName());
        assertEquals("wojciech", body[0].ownerLogin());

        // Verify branches
        assertEquals(1, body[0].branches().size());
        assertEquals("main", body[0].branches().getFirst().name());
        assertEquals("aaa987bbb", body[0].branches().getFirst().lastCommitSha());
    }
}
