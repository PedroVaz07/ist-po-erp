package erp.basket;

import erp.Client;
import erp.Company;
import erp.EntityVisitor;
import erp.Product;
import erp.TransportModality;
import erp.exceptions.InsufficientInventoryException;
import erp.exceptions.UnsuppliedProductException;
import erp.purchase.Order;
import erp.purchase.Purchase;
import erp.purchase.PurchaseLine;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A client's shopping basket at one company: what it intends to buy, and how it
 * wants the purchase shipped.
 *
 * <p>
 * The basket menu is opened <em>over</em> a basket, so this class is the
 * receiver of every command in {@code erp.app.basket}. Its name and package are
 * fixed by that code; its content is yours to define.
 * </p>
 */
public class Basket implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    /** The client the basket belongs to. */
    private final Client _client;

    /** The company the client is buying from. */
    private final Company _company;

    /** The basket's lines, by product identifier. */
    private final Map<Integer, BasketLine> _basketLines = new TreeMap<>();

    /** How the purchase will be split into orders (UNICA by default). */
    private SplitStrategy _strategy = new SingleOrder();

    /** The transport modality (none until the client chooses one). */
    private TransportModality _modality;

    /**
     * The additional services, the last added wrapping the others (none at first).
     */
    private AdditionalService _services;

    /**
     * @param client  the client the basket belongs to.
     * @param company the company the client is buying from.
     */
    public Basket(Client client, Company company) {
        _client = client;
        _company = company;
    }

    // --- getters -----------------------------------------------------------

    /** @return the client the basket belongs to. */
    public Client getClient() {
        return _client;
    }

    /** @return the company the client is buying from. */
    public Company getCompany() {
        return _company;
    }

    /** @return the basket's lines, ordered by product identifier (read-only). */
    public Collection<BasketLine> getLines() {
        return Collections.unmodifiableCollection(_basketLines.values());
    }

    /** @return true if the basket has no lines. */
    public boolean isEmpty() {
        return _basketLines.isEmpty();
    }

    // --- contents ----------------------------------------------------------

    /**
     * Changes the units of a product in the basket. A positive amount adds units
     * (only up to the company's stock); a negative one removes them, and a line
     * left with no units leaves the basket. The basket is not changed when the
     * change is not accepted.
     *
     * @param product the product.
     * @param amount  the number of units to add (negative to remove).
     * @return the outcome of the change and the units the line was left with.
     * @throws UnsuppliedProductException if the company does not supply the
     *                                    product.
     */
    public ChangeResult change(Product product, int amount) throws UnsuppliedProductException {
        if (!_company.supplies(product)) {
            throw new UnsuppliedProductException(_company.getId(), product.getId());
        }

        BasketLine line = _basketLines.get(product.getId());
        int current = (line == null) ? 0 : line.getUnits();
        int updated = current + amount;

        if (line == null && amount <= 0) {
            return new ChangeResult(ChangeOutcome.NOT_IN_BASKET, 0);
        }
        if (updated <= 0) {
            _basketLines.remove(product.getId());
            return new ChangeResult(ChangeOutcome.REMOVED, 0);
        }
        if (updated > _company.availableUnits(product)) {
            return new ChangeResult(ChangeOutcome.NOT_ENOUGH_INVENTORY, current);
        }

        if (line == null) {
            _basketLines.put(product.getId(), new BasketLine(product, amount));
        } else {
            line.addUnits(amount);
        }
        return new ChangeResult(ChangeOutcome.CHANGED, updated);
    }

    /**
     * @param line one of the basket's lines.
     * @return the line's cost, at the company's current selling price.
     */
    public double lineCost(BasketLine line) {
        return line.getUnits() * _company.sellingPrice(line.getProduct());
    }

    /** @return the cost of all the basket's lines. */
    public double totalCost() {
        double total = 0;
        for (BasketLine line : _basketLines.values()) {
            total += lineCost(line);
        }
        return total;
    }

    // --- purchase options --------------------------------------------------

    /** @return how the purchase will be split into orders. */
    public SplitStrategy getSplitStrategy() {
        return _strategy;
    }

    /** @param strategy how the purchase will be split into orders. */
    public void setSplitStrategy(SplitStrategy strategy) {
        _strategy = strategy;
    }

    /** @return true if a transport modality has been chosen. */
    public boolean hasModality() {
        return _modality != null;
    }

    /** @param modality the transport modality of the purchase. */
    public void setModality(TransportModality modality) {
        _modality = modality;
    }

    /**
     * Adds a service to the purchase, wrapping the ones added before it.
     *
     * @param model a service of the kind to add (see
     *              {@link AdditionalService#wrap(AdditionalService)}).
     */
    public void addService(AdditionalService model) {
        _services = model.wrap(_services);
    }

    /**
     * @return the modality's name (or SEM TRANSPORTE) followed by the services'
     *         keys, from the last added (e.g., NORMAL+EMBRULHO+CARTAO_OFERTA).
     */
    public String transportDescription() {
        String description = hasModality() ? _modality.getName() : "SEM TRANSPORTE";
        if (_services != null) {
            description += _services.keys();
        }
        return description;
    }

    // --- checkout ----------------------------------------------------------

    /**
     * Turns the basket into a purchase. Nothing changes unless the company has
     * enough units of every product: then the selling prices are fixed in the
     * purchase's lines, the lines are split into orders by the basket's
     * strategy, each with the basket's modality and services, the units are taken from the company's
     * stock, and the basket is emptied, with no modality, no services and the default strategy.
     *
     * @param id   the purchase's identifier.
     * @param date the purchase's date.
     * @return the new purchase.
     * @throws InsufficientInventoryException if the company does not have enough
     *                                        units of some product.
     */
    public Purchase checkout(int id, int date) throws InsufficientInventoryException {
        for (BasketLine line : _basketLines.values()) {
            if (line.getUnits() > _company.availableUnits(line.getProduct())) {
                throw new InsufficientInventoryException(line.getProduct().getId());
            }
        }

        Purchase purchase = new Purchase(id, _client, _company, date);
        List<PurchaseLine> purchaseLines = new ArrayList<>();
        for (BasketLine line : _basketLines.values()) {
            Product product = line.getProduct();
            PurchaseLine purchaseLine = new PurchaseLine(product, line.getUnits(), _company.sellingPrice(product));
            purchase.addLine(purchaseLine);
            purchaseLines.add(purchaseLine);
        }
        for (List<PurchaseLine> group : _strategy.split(purchaseLines)) {
            Order order = new Order(id, _modality, _services, date);
            order.addObserver(_client);
            for (PurchaseLine purchaseLine : group) {
                order.addLine(purchaseLine);
            }
            purchase.addOrder(order);
        }

        for (BasketLine line : _basketLines.values()) {
            _company.removeUnits(line.getProduct(), line.getUnits());
        }

        _basketLines.clear();
        _modality = null;
        _services = null;
        _strategy = new SingleOrder();

        return purchase;
    }

    // --- visitor -----------------------------------------------------------

    /**
     * @param visitor the visitor that produces the description.
     * @return the basket's description.
     */
    public String accept(EntityVisitor visitor) {
        return visitor.visitBasket(this);
    }
}
