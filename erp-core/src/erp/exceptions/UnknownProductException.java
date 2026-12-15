package erp.exceptions;

/** Thrown when no product is registered with the given identifier. */
public class UnknownProductException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202615112351L;

    /** The unknown identifier. */
    private final int _id;

    /** @param id the unknown identifier. */
    public UnknownProductException(int id) {
        _id = id;
    }

    /** @return the unknown identifier. */
    public int getId() {
        return _id;
    }
}
