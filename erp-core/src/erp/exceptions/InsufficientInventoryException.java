package erp.exceptions;

/** Thrown when a company does not have enough units of a product for a purchase. */
public class InsufficientInventoryException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202610122000L;

    /** The identifier of the product that is lacking. */
    private final int _productId;

    /**
     * @param productId the identifier of the product that is lacking.
     */
    public InsufficientInventoryException(int productId) {
        _productId = productId;
    }

    /** @return the identifier of the product that is lacking. */
    public int getId() {
        return _productId;
    }
}
