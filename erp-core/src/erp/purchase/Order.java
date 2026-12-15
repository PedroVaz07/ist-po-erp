package erp.purchase;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

import erp.TransportModality;
import erp.basket.AdditionalService;
import erp.notification.DeliveryObserver;
import erp.notification.Notification;
import erp.notification.NotificationSubject;

/**
 * An order: some of a purchase's lines, shipped together with a transport
 * modality and, possibly, additional services. Each order keeps its own
 * modality and services.
 */
public class Order implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202611122249L;

    /** The identifier of the purchase the order belongs to. */
    private final int _purchaseId;

    /** The order's lines, by product identifier. */
    private final SortedMap<Integer, PurchaseLine> _purchaseLines = new TreeMap<>();

    /** How the order is shipped. */
    private final TransportModality _modality;

    /** The order's additional services, the last added wrapping the others (null if none). */
    private final AdditionalService _services;

    /** The day the purchase was made. */
    private final int _orderDay;

    /** Who is told about changes in the order's delivery. */
    private final List<DeliveryObserver> _observers = new ArrayList<>();

    /**
     * @param purchaseId the identifier of the purchase the order belongs to.
     * @param modality   how the order is shipped.
     * @param services   the order's additional services (null if none).
     * @param orderDay   the day the purchase was made.
     */
    public Order(int purchaseId, TransportModality modality, AdditionalService services, int orderDay) {
        _purchaseId = purchaseId;
        _modality = modality;
        _services = services;
        _orderDay = orderDay;
    }

    /** @return the identifier of the purchase the order belongs to. */
    public int getPurchaseId() {
        return _purchaseId;
    }

    /** @param line a purchase line to ship in this order. */
    public void addLine(PurchaseLine line) {
        _purchaseLines.put(line.getProduct().getId(), line);
    }

    /** @return the order's lines, ordered by product identifier (read-only). */
    public Collection<PurchaseLine> getLines() {
        return Collections.unmodifiableCollection(_purchaseLines.values());
    }

    /** @return the identifier of the order's first product (by identifier). */
    public int firstProductId() {
        return _purchaseLines.isEmpty() ? 0 : _purchaseLines.firstKey();
    }

    /** @return the base delivery time: the longest of the products' delivery times. */
    public int eta() {
        int max = 0;
        for (PurchaseLine line : _purchaseLines.values()) {
            max = Math.max(max, line.getProduct().getEta());
        }
        return max;
    }

    /** @return the value of the order's products. */
    public double productsValue() {
        double total = 0;
        for (PurchaseLine line : _purchaseLines.values()) {
            total += line.cost();
        }
        return total;
    }

    /** @return the processing cost: 5, or 0 if the products are worth more than 50. */
    public double processingCost() {
        return productsValue() > 50 ? 0 : 5;
    }

    /**
     * @return what the order adds to the products' cost: processing, transport
     *         and additional services.
     */
    public double cost() {
        return processingCost() + _modality.getTariff() + ((_services == null) ? 0 : _services.totalCost());
    }

    /**
     * @return the expected delivery day: the purchase day plus the delivery,
     *         transport and services' times.
     */
    public int deliveryDate() {
        return _orderDay + eta() + _modality.getTime() + ((_services == null) ? 0 : _services.totalTime());
    }

    /**
     * @return the modality's name followed by the services' keys, from the last
     *         added (e.g., NORMAL+EMBRULHO+CARTAO_OFERTA).
     */
    public String transportDescription() {
        return _modality.getName() + ((_services == null) ? "" : _services.keys());
    }

    /** @param observer who will be told about changes in the order's delivery. */
    public void addObserver(DeliveryObserver observer) {
        _observers.add(observer);
    }

    /**
     * Tells the observers if the order is delivered tomorrow or today.
     *
     * @param day the new current day.
     */
    public void dayChanged(int day) {
        if (day == deliveryDate() - 1) {
            notifyObservers(NotificationSubject.ENTREGA_AMANHA);
        } else if (day == deliveryDate()) {
            notifyObservers(NotificationSubject.ENTREGUE);
        }
    }

    /** @param subject what happened to the order. */
    private void notifyObservers(NotificationSubject subject) {
        Notification notification = new Notification(subject, this);
        for (DeliveryObserver observer : _observers) {
            observer.update(notification);
        }
    }
}
