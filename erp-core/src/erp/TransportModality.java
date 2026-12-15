package erp;

import java.io.Serializable;

/** A transport modality: a service level with its own tariff and transport time. */
public class TransportModality implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202619112200L;

    /** The modality's name (e.g., NORMAL). */
    private final String _name;

    /** What the modality adds to an order's cost. */
    private final int _tariff;

    /** What the modality adds to an order's delivery time, in days. */
    private final int _time;

    /**
     * @param name   the modality's name.
     * @param tariff what the modality adds to an order's cost.
     * @param time   what the modality adds to an order's delivery time, in days.
     */
    public TransportModality(String name, int tariff, int time) {
        _name = name;
        _tariff = tariff;
        _time = time;
    }

    /** @return the modality's name. */
    public String getName() {
        return _name;
    }

    /** @return what the modality adds to an order's cost. */
    public int getTariff() {
        return _tariff;
    }

    /** @return what the modality adds to an order's delivery time, in days. */
    public int getTime() {
        return _time;
    }
}
