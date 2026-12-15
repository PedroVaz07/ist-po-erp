package erp.purchase;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import erp.Client;
import erp.Company;
import erp.EntityVisitor;

/**
 * A purchase made by a client to a company on a given date, resulting from a
 * finalized basket.
 */
public class Purchase implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202610121921L;

    /** The purchase's identifier. */
    private final int _id;

    /** The client who made the purchase. */
    private final Client _client;

    /** The company the client bought from. */
    private final Company _company;

    /** The day the purchase was made. */
    private final int _date;

    /** The purchase's lines, by product identifier. */
    private final Map<Integer, PurchaseLine> _purchaseLines = new TreeMap<>();

    /** The purchase's orders, in the order they were created. */
    private final List<Order> _orders = new ArrayList<>();

    /**
     * @param id      the purchase's identifier.
     * @param client  the client who made the purchase.
     * @param company the company the client bought from.
     * @param date    the day the purchase was made.
     */
    public Purchase(int id, Client client, Company company, int date) {
        _id = id;
        _client = client;
        _company = company;
        _date = date;
    }

    /** @return the purchase's identifier. */
    public int getId() {
        return _id;
    }

    /** @return the client who made the purchase. */
    public Client getClient() {
        return _client;
    }

    /** @return the company the client bought from. */
    public Company getCompany() {
        return _company;
    }

    /** @return the day the purchase was made. */
    public int getDate() {
        return _date;
    }

    /** @param line a line to add to the purchase (while it is being made). */
    public void addLine(PurchaseLine line) {
        _purchaseLines.put(line.getProduct().getId(), line);
    }

    /** @return the purchase's lines, ordered by product identifier (read-only). */
    public Collection<PurchaseLine> getLines() {
        return Collections.unmodifiableCollection(_purchaseLines.values());
    }

    /** @return the cost of all the purchase's products, at the fixed prices. */
    public double productsCost() {
        double total = 0;
        for (PurchaseLine line : _purchaseLines.values()) {
            total += line.cost();
        }
        return total;
    }

    /** @param order an order of the purchase (while it is being made). */
    public void addOrder(Order order) {
        _orders.add(order);
    }

    /**
     * @return the purchase's orders, by expected delivery day and, on a tie, by
     *         the identifier of their first product (read-only).
     */
    public List<Order> getOrders() {
        List<Order> sorted = new ArrayList<>(_orders);
        sorted.sort(Comparator.comparingInt(Order::deliveryDate).thenComparingInt(Order::firstProductId));
        return Collections.unmodifiableList(sorted);
    }

    /** @return what the orders add to the products' cost. */
    public double ordersCost() {
        double total = 0;
        for (Order order : _orders) {
            total += order.cost();
        }
        return total;
    }

    /** @return the purchase's total cost: products plus orders. */
    public double totalCost() {
        return productsCost() + ordersCost();
    }

    /**
     * Tells the purchase's orders that the day changed.
     *
     * @param day the new current day.
     */
    public void dayChanged(int day) {
        for (Order order : getOrders()) {
            order.dayChanged(day);
        }
    }

    /**
     * @param visitor the visitor that produces the description.
     * @return the purchase's description.
     */
    public String accept(EntityVisitor visitor) {
        return visitor.visitPurchase(this);
    }
}
