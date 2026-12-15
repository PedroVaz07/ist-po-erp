package erp;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import erp.basket.Basket;
import erp.notification.DefaultNotificationMethod;
import erp.notification.DeliveryObserver;
import erp.notification.Notification;
import erp.notification.NotificationMethod;

/**
 * A client, identified by its e-mail address, with one basket per company where
 * it buys.
 */
public class Client implements DeliveryObserver {

    @java.io.Serial
    private static final long serialVersionUID = 202611111558L;

    /** The client's e-mail address (its identifier). */
    private final String _email;

    /** The client's name. */
    private final String _name;

    /** How much the client has spent in purchases. */
    private double _totalSpent = 0;

    /** The client's baskets, by company identifier. */
    private final Map<Integer, Basket> _basketMap = new TreeMap<>();

    /** How the client receives notifications. */
    private NotificationMethod _notificationMethod = new DefaultNotificationMethod();

    /**
     * @param email the client's e-mail address (its identifier).
     * @param name  the client's name.
     */
    public Client(String email, String name) {
        _email = email;
        _name = name;
    }

    /** @return the client's e-mail address. */
    public String getEmail() {
        return _email;
    }

    /** @return the client's name. */
    public String getName() {
        return _name;
    }

    /** @return how much the client has spent in purchases. */
    public double getTotalSpent() {
        return _totalSpent;
    }

    /** @param amount the cost of a purchase the client has just made. */
    public void addSpending(double amount) {
        _totalSpent += amount;
    }

    /**
     * Gets the client's basket at a company, creating it empty if needed.
     *
     * @param company the company.
     * @return the client's basket at that company.
     */
    public Basket getBasket(Company company) {
        Basket basket = _basketMap.get(company.getId());
        if (basket == null) {
            basket = new Basket(this, company);
            _basketMap.put(company.getId(), basket);
        }
        return basket;
    }

    /** @param method the new way of receiving notifications. */
    public void setNotificationMethod(NotificationMethod method) {
        _notificationMethod = method;
    }

    /** @see erp.notification.DeliveryObserver#update(Notification) */
    @Override
    public void update(Notification notification) {
        _notificationMethod.send(notification);
    }

    /**
     * Returns the notifications not yet seen and forgets them.
     *
     * @return the notifications, in the order they arrived.
     */
    public List<Notification> collectNotifications() {
        return _notificationMethod.collect();
    }

    /**
     * @param visitor the visitor that produces the description.
     * @return the client's description.
     */
    public String accept(EntityVisitor visitor) {
        return visitor.visitClient(this);
    }
}
