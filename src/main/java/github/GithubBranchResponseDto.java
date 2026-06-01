package github;

record GithubBranchResponseDto(String name, Commit commit) {
    record Commit(String sha) {}
}