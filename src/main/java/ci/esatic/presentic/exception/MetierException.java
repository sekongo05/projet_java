package ci.esatic.presentic.exception;

public class MetierException extends RuntimeException {

    public MetierException(String message) {
        super(message);
    }

    public MetierException(String message, Throwable cause) {
        super(message, cause);
    }
}
