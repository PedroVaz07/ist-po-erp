package erp;

import java.io.Serializable;

/** The supply of one product by one company: the units it holds and its price factor. */
public class Supply implements Serializable {
    @java.io.Serial
    private static final long serialVersionUID = 202617111349L;

    private final Company _company;
    private final Product _product;
    private int _units;
    private double _factor;

    public Supply(Company company, Product product, int units, double factor) {
        _company = company;
        _product = product;
        _units = units;
        _factor = factor;
    }

    public String accept(EntityVisitor visitor) {
        return visitor.visitSupply(this);
    }

    public Company getCompany() {
        return _company;
    }

    public Product getProduct() {
        return _product;
    }

    public int getUnits() {
        return _units;
    }

    public double getFactor() {
        return _factor;
    }

    public double sellingPrice() {
        return Math.round(_product.recommendedPrice() * _factor * 100) / 100.0;
    }

    void change(int amount, double factor) {
        _units += amount;
        _factor = factor;
    }

}
