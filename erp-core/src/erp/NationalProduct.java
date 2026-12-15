package erp;

/**
 * A national product: its recommended price depends on the units available in
 * all companies.
 */
public class NationalProduct extends Product {

    @java.io.Serial
    private static final long serialVersionUID = 202615112308L;

    /**
     * @param id        the product's identifier.
     * @param name      the product's name.
     * @param category  the product's category.
     * @param basePrice the product's base price.
     * @param eta       the product's delivery time, in days.
     */
    public NationalProduct(int id, String name, Category category, int basePrice, int eta) {
        super(id, name, category, basePrice, eta);
    }

    /**
     * @return the base price, increased by 30% if there are fewer than 100 units
     *         in all companies, or decreased by 10% if there are more than 10000.
     */
    @Override
    public double recommendedPrice() {
        int units = totalUnits();
        if (units < 100) {
            return 1.3 * getBasePrice();
        }
        if (units > 10000) {
            return 0.9 * getBasePrice();
        }
        return getBasePrice();
    }

    /** @see erp.Product#accept(EntityVisitor) */
    @Override
    public String accept(EntityVisitor visitor) {
        return visitor.visitNationalProduct(this);
    }
}
