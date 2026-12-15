package erp.basket;

import java.io.Serializable;

import erp.Product;

/** A line of a basket: a product and how many units of it the client wants. */
public class BasketLine implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202603121535L;

    /** The product wanted. */
    private final Product _product;

    /** The number of units wanted. */
    private int _units;

    /**
     * @param product the product wanted.
     * @param units   the number of units wanted.
     */
    public BasketLine(Product product, int units) {
        _product = product;
        _units = units;
    }

    /** @return the product wanted. */
    public Product getProduct() {
        return _product;
    }

    /** @return the number of units wanted. */
    public int getUnits() {
        return _units;
    }

    /** @param units the units to add to the line (negative to remove). */
    public void addUnits(int units) {
        _units += units;
    }
}
