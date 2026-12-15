package erp.notification;

import java.io.Serializable;
import java.util.List;

/** A way of delivering notifications to their receiver. */
public interface NotificationMethod extends Serializable {

    /** @param notification the notification to deliver. */
    void send(Notification notification);

    /**
     * Returns the notifications kept for later and forgets them. Methods that
     * deliver immediately keep nothing.
     *
     * @return the notifications not yet seen, in the order they arrived.
     */
    default List<Notification> collect() {
        return List.of();
    }
}
