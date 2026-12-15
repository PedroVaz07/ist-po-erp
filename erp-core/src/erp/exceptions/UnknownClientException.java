package erp.exceptions;

/** Thrown when no client is registered with the given e-mail address. */
public class UnknownClientException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202613111940L;

    /** The unknown e-mail address. */
    private final String _email;

    /** @param email the unknown e-mail address. */
    public UnknownClientException(String email) {
        _email = email;
    }

    /** @return the unknown e-mail address. */
    public String getEmail() {
        return _email;
    }
}
