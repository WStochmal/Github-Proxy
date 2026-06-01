package github;

record GithubRepositoryResponseDto(String name, Owner owner, boolean fork) {
    record Owner(String login){}
}
