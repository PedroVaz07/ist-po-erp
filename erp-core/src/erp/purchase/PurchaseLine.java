package erp.purchase;

import java.io.Serializable;

import erp.Product;

/**
 * A line of a purchase: a product, its quantity and the unit price fixed when
 * the purchase was made.
 */
public class PurchaseLine implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202610121915L;

    /** The product bought. */
    private final Product _product;

    /** The number of units bought. */
    private final int _amount;

    /** The selling price of one unit when the purchase was made. */
    private final double _unitPrice;

    /**
     * @param product   the product bought.
     * @param amount    the number of units bought.
     * @param unitPrice the selling price of one unit when the purchase was made.
     */
    public PurchaseLine(Product product, int amount, double unitPrice) {
        _product = product;
        _amount = amount;
        _unitPrice = unitPrice;
    }

    /** @return the product bought. */
    public Product getProduct() {
        return _product;
    }

    /** @return the number of units bought. */
    public int getAmount() {
        return _amount;
    }

    /** @return the fixed price of one unit. */
    public double getUnitPrice() {
        return _unitPrice;
    }

    /** @return the line's cost (units times the fixed unit price). */
    public double cost() {
        return _amount * _unitPrice;
    }
}
