package erp;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** A company, which supplies products and is identified by a number. */
public class Company implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202611111558L;

    /** The company's identifier. */
    private final int _id;

    /** The company's name. */
    private final String _name;

    /** The products the company supplies, by product identifier. */
    private final Map<Integer, Supply> _supplies = new TreeMap<>();

    /** The clients who bought from the company, by e-mail (regardless of case). */
    private final Map<String, Client> _clients = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    /**
     * @param id   the company's identifier.
     * @param name the company's name.
     */
    public Company(int id, String name) {
        _id = id;
        _name = name;
    }

    /** @return the company's identifier. */
    public int getId() {
        return _id;
    }

    /** @return the company's name. */
    public String getName() {
        return _name;
    }

    // --- supplies ----------------------------------------------------------

    /** @param supply a product the company starts supplying. */
    public void addSupply(Supply supply) {
        _supplies.put(supply.getProduct().getId(), supply);
    }

    /**
     * @param id a product's identifier.
     * @return the company's supply of that product (null if it does not supply it).
     */
    public Supply getSupply(int id) {
        return _supplies.get(id);
    }

    /** @return the company's supplies, ordered by product identifier (read-only). */
    public Collection<Supply> getSupplies() {
        return Collections.unmodifiableCollection(_supplies.values());
    }

    /**
     * @param product a product.
     * @return true if the company supplies the product (even with no units left).
     */
    public boolean supplies(Product product) {
        return _supplies.containsKey(product.getId());
    }

    /**
     * @param product a product.
     * @return the units of the product the company has (0 if it does not supply it).
     */
    public int availableUnits(Product product) {
        Supply supply = _supplies.get(product.getId());
        if (supply == null) {
            return 0;
        }
        return supply.getUnits();
    }

    /**
     * @param product a product.
     * @return the company's current selling price of the product (0 if it does
     *         not supply it).
     */
    public double sellingPrice(Product product) {
        Supply supply = _supplies.get(product.getId());
        if (supply == null) {
            return 0;
        }
        return supply.sellingPrice();
    }

    /**
     * Takes sold units out of the company's stock, keeping the price factor.
     *
     * @param product a product the company supplies.
     * @param units   the number of units sold (no more than available).
     */
    public void removeUnits(Product product, int units) {
        Supply supply = _supplies.get(product.getId());
        supply.change(-units, supply.getFactor());
    }

    // --- clients -----------------------------------------------------------

    /** @return the clients who bought from the company, ordered by e-mail (read-only). */
    public Collection<Client> getClients() {
        return Collections.unmodifiableCollection(_clients.values());
    }

    /** @param client a client who bought from the company. */
    public void follow(Client client) {
        _clients.put(client.getEmail(), client);
    }

    // --- visitor -----------------------------------------------------------

    /**
     * @param visitor the visitor that produces the description.
     * @return the company's description.
     */
    public String accept(EntityVisitor visitor) {
        return visitor.visitCompany(this);
    }
}
