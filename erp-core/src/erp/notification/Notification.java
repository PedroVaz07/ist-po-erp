package erp.notification;

import java.io.Serializable;

import erp.EntityVisitor;
import erp.purchase.Order;

/** A notification about an order: its subject and the order it refers to. */
public class Notification implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202614122219L;

    /** What happened to the order. */
    private final NotificationSubject _subject;

    /** The order the notification refers to. */
    private final Order _order;

    /**
     * @param subject what happened to the order.
     * @param order   the order the notification refers to.
     */
    public Notification(NotificationSubject subject, Order order) {
        _subject = subject;
        _order = order;
    }

    /** @return what happened to the order. */
    public NotificationSubject getSubject() {
        return _subject;
    }

    /** @return the order the notification refers to. */
    public Order getOrder() {
        return _order;
    }

    /**
     * @param visitor the visitor that produces the description.
     * @return the notification's description.
     */
    public String accept(EntityVisitor visitor) {
        return visitor.visitNotification(this);
    }
}
