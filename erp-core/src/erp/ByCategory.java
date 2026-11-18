package erp;

public class ByCategory implements SearchCriterion {
    @java.io.Serial
    private static final long serialVersionUID = 202611181536L;

    @Override
    public boolean matches(Product product, String term) {
        return product.getCategory().name().equalsIgnoreCase(term);
    }
}
