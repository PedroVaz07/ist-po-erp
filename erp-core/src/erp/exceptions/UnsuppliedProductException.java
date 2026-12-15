package erp.exceptions;

/** Thrown when a company does not supply the given product. */
public class UnsuppliedProductException extends Exception {

    @java.io.Serial
    private static final long serialVersionUID = 202603121619L;

    /** The company's identifier. */
    private final int _idCompany;

    /** The product's identifier. */
    private final int _idProduct;

    /**
     * @param idCompany the company's identifier.
     * @param idProduct the product's identifier.
     */
    public UnsuppliedProductException(int idCompany, int idProduct) {
        _idCompany = idCompany;
        _idProduct = idProduct;
    }

    /** @return the company's identifier. */
    public int getIdCompany() {
        return _idCompany;
    }

    /** @return the product's identifier. */
    public int getIdProduct() {
        return _idProduct;
    }
}
