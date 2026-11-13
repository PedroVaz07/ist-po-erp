package erp.exceptions;

/** Thrown when no company is registered with the given identifier. */

public class UnknownClientException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202613111940L;

    private String _email;

    public UnknownClientException(String email) {
        _email = email;
    }

    public String getEmail() {
        return _email;
    }

}