package erp;

import java.io.Serializable;

public class Company implements Serializable {
    @java.io.Serial
    private static final long serialVersionUID = 20261111558L;
    private final int _id;
    private String _name;

    public Company(int id, String name) {
        _id = id;
        _name = name;
    }

    public int getId() {
        return _id;
    }

    @Override
    public String toString() {
        return _id + " - " + _name;
    }

}
