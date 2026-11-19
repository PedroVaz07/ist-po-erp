package erp;

/** An imported product: its recommended price is the base price corrected by the customs tax. */
public class ImportedProduct extends Product {

    @java.io.Serial
    private static final long serialVersionUID = 202615112308L;

    private final String _country;
    private final double _tax;

    public ImportedProduct(int id, String name, Category category, int basePrice, int eta, String country, double tax) {
        super(id, name, category, basePrice, eta);
        _country = country;
        _tax = tax;
    }

    public String accept(EntityVisitor visitor) {
        return visitor.visitImportedProduct(this);
    }

    @Override
    public double recommendedPrice() {
        return getBasePrice() * (100 + _tax) / 100;
    }

    public String getCountry() {
        return _country;
    }

    public double getTax() {
        return _tax;
    }

    @Override
    public boolean hasOrigin(String country) {
        return _country.equalsIgnoreCase(country);
    }
}
