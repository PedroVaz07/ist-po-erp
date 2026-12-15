package erp;

/** Search criterion: products whose name is the given term (regardless of case). */
public class ByName implements SearchCriterion {

    @java.io.Serial
    private static final long serialVersionUID = 202618111523L;

    /** @see erp.SearchCriterion#matches(Product, String) */
    @Override
    public boolean matches(Product product, String term) {
        return product.getName().equalsIgnoreCase(term);
    }
}
