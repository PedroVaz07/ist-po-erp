package erp;

/**
 * An imported product: its recommended price is the base price corrected by the
 * customs tax.
 */
public class ImportedProduct extends Product {

    @java.io.Serial
    private static final long serialVersionUID = 202615112308L;

    /** The country the product comes from. */
    private final String _country;

    /** The customs tax, as a percentage. */
    private final double _tax;

    /**
     * @param id        the product's identifier.
     * @param name      the product's name.
     * @param category  the product's category.
     * @param basePrice the product's base price.
     * @param eta       the product's delivery time, in days.
     * @param country   the country the product comes from.
     * @param tax       the customs tax, as a percentage.
     */
    public ImportedProduct(int id, String name, Category category, int basePrice, int eta, String country,
            double tax) {
        super(id, name, category, basePrice, eta);
        _country = country;
        _tax = tax;
    }

    /** @return the country the product comes from. */
    public String getCountry() {
        return _country;
    }

    /** @return the customs tax, as a percentage. */
    public double getTax() {
        return _tax;
    }

    /** @return the base price increased by the customs tax. */
    @Override
    public double recommendedPrice() {
        return getBasePrice() * (100 + _tax) / 100;
    }

    /** @see erp.Product#hasOrigin(String) */
    @Override
    public boolean hasOrigin(String country) {
        return _country.equalsIgnoreCase(country);
    }

    /** @see erp.Product#accept(EntityVisitor) */
    @Override
    public String accept(EntityVisitor visitor) {
        return visitor.visitImportedProduct(this);
    }
}
