package academy.backend.market_pulse.exception;

public class TInvestApiException extends RuntimeException {

    public TInvestApiException(String message) {
        super(message);
    }

    public TInvestApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
