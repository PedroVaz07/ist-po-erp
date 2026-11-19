package erp;

/** Search criterion: products whose country of origin is the given term (only imported products have one). */
public class ByOrigin implements SearchCriterion {
    @java.io.Serial
    private static final long serialVersionUID = 202611181549L;

    @Override
    public boolean matches(Product product, String term) {
        return product.hasOrigin(term);
    }
}
