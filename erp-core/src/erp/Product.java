package erp;

import java.io.Serializable;
import java.util.List;
import java.util.ArrayList;

/** A product of the global registry. Its recommended price depends on its provenance (subclasses). */
public abstract class Product implements Serializable {
    @java.io.Serial
    private static final long serialVersionUID = 202615112240L;
    private final int _id;
    private final String _name;
    private final Category _category;
    private final int _basePrice;
    private final int _eta;
    private final List<Supply> _supplies = new ArrayList<>();

    public Product(int id, String name, Category category, int basePrice, int eta) {
        _id = id;
        _name = name;
        _category = category;
        _basePrice = basePrice;
        _eta = eta;

    }

    public abstract String accept(EntityVisitor visitor);

    public int getId() {
        return _id;
    }

    public String getName() {
        return _name;
    }

    public Category getCategory() {
        return _category;
    }

    public int getBasePrice() {
        return _basePrice;
    }

    public int getEta() {
        return _eta;
    }

    public int totalUnits() {
        int total = 0;
        for (Supply s : _supplies) {
            total += s.getUnits();
        }
        return total;
    }

    public abstract double recommendedPrice();

    public void addSupply(Supply supply) {
        _supplies.add(supply);
    }

    public boolean hasOrigin(String country) {
        return false;
    }

}
