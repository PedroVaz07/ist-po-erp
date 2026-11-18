package erp;

public class ByOrigin implements SearchCriterion {
    @java.io.Serial
    private static final long serialVersionUID = 202611181549L;

    @Override
    public boolean matches(Product product, String term) {
        return product.hasOrigin(term);
    }
}
