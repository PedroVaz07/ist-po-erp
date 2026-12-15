package erp.basket;

import java.io.Serializable;

/**
 * An additional service of an order (Decorator pattern): each service wraps the
 * services added before it, adding its own cost and time to theirs. A new
 * service only needs a new subclass.
 */
public abstract class AdditionalService implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202610121556L;

    /** The services added before this one (null if this is the first). */
    private final AdditionalService _inner;

    /**
     * @param inner the services added before this one (null if none).
     */
    public AdditionalService(AdditionalService inner) {
        _inner = inner;
    }

    /** @return this service's key (e.g., EMBRULHO). */
    public abstract String getKey();

    /** @return this service's own additional cost. */
    public abstract int getCost();

    /** @return this service's own additional time, in days. */
    public abstract int getTime();

    /**
     * Creates a new service of the same kind, wrapping the given services. This
     * lets a registered service act as a model for adding it to a basket.
     *
     * @param inner the services added before the new one (null if none).
     * @return the new service.
     */
    public abstract AdditionalService wrap(AdditionalService inner);

    /**
     * @return the keys of this service and of the inner ones, each preceded by
     *         "+", from the last added to the first (e.g., +EMBRULHO+CARTAO_OFERTA).
     */
    public String keys() {
        return "+" + getKey() + (_inner == null ? "" : _inner.keys());
    }

    /** @return the additional cost of this service and of the inner ones. */
    public int totalCost() {
        return getCost() + (_inner == null ? 0 : _inner.totalCost());
    }

    /** @return the additional time of this service and of the inner ones. */
    public int totalTime() {
        return getTime() + (_inner == null ? 0 : _inner.totalTime());
    }
}
