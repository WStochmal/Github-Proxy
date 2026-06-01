package github;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/github/users")
final class GithubProxyController {

    private final GithubProxyService githubProxyService;

    GithubProxyController(GithubProxyService githubProxyService) {
        this.githubProxyService = githubProxyService;
    }

    @GetMapping("/{username}/repositories")
    List<RepositoryResponseDto> getRepositories(@PathVariable String username) {
        return githubProxyService.getRepositories(username);
    }
}
