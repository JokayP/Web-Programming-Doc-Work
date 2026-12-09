package ec.edu.uce.skillcheck.core.error;

/**
 * The endpoint needs an authenticated subject but the request has none. When the security module is
 * enabled this is produced by the filter chain; the check here keeps the attempt module usable on
 * its own.
 */
public class AuthenticationRequiredException extends RuntimeException {

    public AuthenticationRequiredException() {
        super("Authentication is required.");
    }
}
