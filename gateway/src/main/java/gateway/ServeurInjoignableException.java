package gateway;

// Le serveur ne répond pas : la passerelle peut décider seule
public class ServeurInjoignableException extends ServeurException {
    public ServeurInjoignableException(String message) {
        super(message);
    }

    public ServeurInjoignableException(String message, Throwable cause) {
        super(message, cause);
    }
}
