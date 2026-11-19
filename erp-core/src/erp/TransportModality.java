package erp;

import java.io.Serializable;

/**
 * A transport modality: a service level with its own tariff and transport time.
 */
public class TransportModality implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202611192200L;

    private final String _name;
    private final int _tariff;
    private final int _time;

    public TransportModality(String name, int tariff, int time) {
        _name = name;
        _tariff = tariff;
        _time = time;
    }

    public String getName() {
        return _name;
    }

    public int getTariff() {
        return _tariff;
    }

    public int getTime() {
        return _time;
    }
}