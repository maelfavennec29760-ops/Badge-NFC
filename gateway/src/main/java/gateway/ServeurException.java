package gateway;

public class ServeurException extends Exception {
    public ServeurException(String message) {
        super(message);
    }

    public ServeurException(String message, Throwable cause) {
        super(message, cause);
    }
}
