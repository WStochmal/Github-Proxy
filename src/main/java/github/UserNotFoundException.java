package github;

final class UserNotFoundException extends RuntimeException {
    UserNotFoundException (String msg)
    {
        super(msg);
    }
}
