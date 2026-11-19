package erp;

/** A national product: its recommended price depends on the units available in all companies. */
public class NationalProduct extends Product {

    @java.io.Serial
    private static final long serialVersionUID = 202615112308L;

    public NationalProduct(int id, String name, Category category, int basePrice, int eta) {
        super(id, name, category, basePrice, eta);
    }

    public String accept(EntityVisitor visitor) {
        return visitor.visitNationalProduct(this);
    }

    @Override
    public double recommendedPrice() {
        if (this.totalUnits() < 100) {
            return 1.3 * this.getBasePrice();
        }

        if (this.totalUnits() > 10000) {
            return 0.9 * this.getBasePrice();
        }
        return this.getBasePrice();

    }

}
