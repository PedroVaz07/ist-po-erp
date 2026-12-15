package erp.notification;

import java.io.Serializable;

/** Something interested in being told about changes in an order's delivery. */
public interface DeliveryObserver extends Serializable {

    /** @param notification what happened to the order. */
    void update(Notification notification);
}
