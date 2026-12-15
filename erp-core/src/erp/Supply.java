package erp;

import java.io.Serializable;

/**
 * The supply of one product by one company: the units it holds and its price
 * factor.
 */
public class Supply implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202617111349L;

    /** The company that holds the product. */
    private final Company _company;

    /** The product supplied. */
    private final Product _product;

    /** The units the company holds. */
    private int _units;

    /** The factor applied to the recommended price. */
    private double _factor;

    /**
     * @param company the company that holds the product.
     * @param product the product supplied.
     * @param units   the units the company holds.
     * @param factor  the factor applied to the recommended price.
     */
    public Supply(Company company, Product product, int units, double factor) {
        _company = company;
        _product = product;
        _units = units;
        _factor = factor;
    }

    /** @return the company that holds the product. */
    public Company getCompany() {
        return _company;
    }

    /** @return the product supplied. */
    public Product getProduct() {
        return _product;
    }

    /** @return the units the company holds. */
    public int getUnits() {
        return _units;
    }

    /** @return the factor applied to the recommended price. */
    public double getFactor() {
        return _factor;
    }

    /** @return the price of one unit: the recommended price times the factor, rounded to cents. */
    public double sellingPrice() {
        return Math.round(_product.recommendedPrice() * _factor * 100) / 100.0;
    }

    /**
     * @param amount the units to add (negative to remove).
     * @param factor the new price factor.
     */
    void change(int amount, double factor) {
        _units += amount;
        _factor = factor;
    }

    /**
     * @param visitor the visitor that produces the description.
     * @return the supply's description.
     */
    public String accept(EntityVisitor visitor) {
        return visitor.visitSupply(this);
    }
}
