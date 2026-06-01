package github;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class GithubClient {

    private final RestClient restClient;

    GithubClient(@Value("${github.api.url}") String apiUrl) {
        this.restClient = RestClient.builder().baseUrl(apiUrl).build();
    }

    GithubRepositoryResponseDto[] getUserRepositories(String username) {
        return restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .onStatus(
                        HttpStatus.NOT_FOUND::equals,
                        (request, response) -> {
                            throw new UserNotFoundException("Github user " + username + " not found");
                        })
                .body(GithubRepositoryResponseDto[].class);
    }

    GithubBranchResponseDto[] getBranches(String owner, String repo) {
        return restClient.get()
                .uri("/repos/{owner}/{repo}/branches", owner, repo)
                .retrieve()
                .body(GithubBranchResponseDto[].class);
    }
}
