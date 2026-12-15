package erp.exceptions;

/** Thrown when no purchase has the given identifier. */
public class UnknownPurchaseException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202614122205L;

    /** The unknown identifier. */
    private final int _purchaseId;

    /**
     * @param purchaseId the unknown identifier.
     */
    public UnknownPurchaseException(int purchaseId) {
        _purchaseId = purchaseId;
    }

    /** @return the unknown identifier. */
    public int getId() {
        return _purchaseId;
    }
}
