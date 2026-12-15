package erp;

/** Search criterion: products whose category is the given term (regardless of case). */
public class ByCategory implements SearchCriterion {

    @java.io.Serial
    private static final long serialVersionUID = 202618111536L;

    /** @see erp.SearchCriterion#matches(Product, String) */
    @Override
    public boolean matches(Product product, String term) {
        return product.getCategory().name().equalsIgnoreCase(term);
    }
}
