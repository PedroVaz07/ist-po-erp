package erp;

import java.io.Serializable;

public abstract class Product implements Serializable {
    @java.io.Serial
    private static final long serialVersionUID = 202615112240L;
    private final int _id;
    private final String _name;
    private final Category _category;
    private final int _basePrice;
    private final int _eta;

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
        return 0;
    }

    public abstract double recommendedPrice();

}
