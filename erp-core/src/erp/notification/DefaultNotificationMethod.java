package erp.notification;

import java.util.ArrayList;
import java.util.List;

/** Keeps notifications until their receiver asks for them. */
public class DefaultNotificationMethod implements NotificationMethod {

    @java.io.Serial
    private static final long serialVersionUID = 202614122227L;

    /** The notifications not yet seen, in the order they arrived. */
    private List<Notification> _pending = new ArrayList<>();

    /** @see erp.notification.NotificationMethod#send(Notification) */
    @Override
    public void send(Notification notification) {
        _pending.add(notification);
    }

    /** @see erp.notification.NotificationMethod#collect() */
    @Override
    public List<Notification> collect() {
        List<Notification> seen = _pending;
        _pending = new ArrayList<>();
        return seen;
    }
}
