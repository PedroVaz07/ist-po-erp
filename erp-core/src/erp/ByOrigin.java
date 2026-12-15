package erp;

/**
 * Search criterion: products whose country of origin is the given term
 * (regardless of case). Only imported products have a country of origin.
 */
public class ByOrigin implements SearchCriterion {

    @java.io.Serial
    private static final long serialVersionUID = 202618111549L;

    /** @see erp.SearchCriterion#matches(Product, String) */
    @Override
    public boolean matches(Product product, String term) {
        return product.hasOrigin(term);
    }
}
