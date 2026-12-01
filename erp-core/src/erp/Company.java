package erp;

import java.util.TreeMap;
import java.util.Collection;
import java.util.Map;
import java.io.Serializable;

/** A company, which supplies products and is identified by a number. */
public class Company implements Serializable {
    @java.io.Serial
    private static final long serialVersionUID = 20261111558L;
    private final int _id;
    private final String _name;
    private final Map<Integer, Supply> _supplies = new TreeMap<>();

    public Company(int id, String name) {
        _id = id;
        _name = name;
    }

    public String accept(EntityVisitor visitor) {
        return visitor.visitCompany(this);
    }

    public int getId() {
        return _id;
    }

    public String getName() {
        return _name;
    }

    public void addSupply(Supply supply) {
        _supplies.put(supply.getProduct().getId(), supply);
    }

    public Supply getSupply(int id) {
        return _supplies.get(id);
    }

    public Collection<Supply> getSupplies() {
        return _supplies.values();
    }

    public boolean supplies(Product product) {
        return _supplies.containsKey(product.getId());
    }

    public int availableUnits(Product product) {
        Supply supply = _supplies.get(product.getId());
        if (supply == null) {
            return 0;
        }
        return supply.getUnits();
    }

}
