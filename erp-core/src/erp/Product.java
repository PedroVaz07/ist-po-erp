package erp;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;

/**
 * A product of the global registry. Its recommended price depends on its
 * provenance (subclasses).
 */
public abstract class Product implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202615112240L;

    /** The product's identifier. */
    private final int _id;

    /** The product's name. */
    private final String _name;

    /** The product's category. */
    private final Category _category;

    /** The product's base price. */
    private final int _basePrice;

    /** The product's delivery time, in days. */
    private final int _eta;

    /** The supplies of this product, one per company, keyed by company identifier. */
    private final Map<Integer, Supply> _supplies = new TreeMap<>();

    /**
     * @param id        the product's identifier.
     * @param name      the product's name.
     * @param category  the product's category.
     * @param basePrice the product's base price.
     * @param eta       the product's delivery time, in days.
     */
    Product(int id, String name, Category category, int basePrice, int eta) {
        _id = id;
        _name = name;
        _category = category;
        _basePrice = basePrice;
        _eta = eta;
    }

    /** @return the product's identifier. */
    public int getId() {
        return _id;
    }

    /** @return the product's name. */
    public String getName() {
        return _name;
    }

    /** @return the product's category. */
    public Category getCategory() {
        return _category;
    }

    /** @return the product's base price. */
    public int getBasePrice() {
        return _basePrice;
    }

    /** @return the product's delivery time, in days. */
    public int getEta() {
        return _eta;
    }

    /** @return the units of the product held by all companies. */
    public int totalUnits() {
        int total = 0;
        for (Supply supply : _supplies.values()) {
            total += supply.getUnits();
        }
        return total;
    }

    /** @param supply a company's supply of this product. */
    public void addSupply(Supply supply) {
        _supplies.put(supply.getCompany().getId(), supply);
    }

    /**
     * @param country a country.
     * @return whether the product comes from that country (false, unless the
     *         product is imported).
     */
    public boolean hasOrigin(String country) {
        return false;
    }

    /** @return the product's recommended price. */
    public abstract double recommendedPrice();

    /**
     * @param visitor the visitor that produces the description.
     * @return the product's description.
     */
    public abstract String accept(EntityVisitor visitor);
}
