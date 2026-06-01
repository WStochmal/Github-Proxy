package github;

import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
final class GithubProxyService {

    private final GithubClient githubClient;
    private final ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();

    GithubProxyService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    List<RepositoryResponseDto> getRepositories(String username){
        GithubRepositoryResponseDto[] userRepositories = githubClient.getUserRepositories(username);

        List<CompletableFuture<RepositoryResponseDto>> repositoryAsyncResults = Arrays.stream(userRepositories)
                .filter(repo -> !repo.fork())
                .map(repo -> CompletableFuture.supplyAsync(() -> {
                    GithubBranchResponseDto[] userBranches = githubClient.getBranches(username, repo.name());
                    return new RepositoryResponseDto(
                            repo.name(),
                            repo.owner().login(),
                            Arrays.stream(userBranches)
                                    .map(branch -> new BranchResponseDto(
                                            branch.name(),
                                            branch.commit().sha()))
                                    .toList()
                    );
                }, executorService))
                .toList();

        return repositoryAsyncResults.stream()
                .map(CompletableFuture::join)
                .toList();

    }
}
