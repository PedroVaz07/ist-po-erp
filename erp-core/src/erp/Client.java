package erp;

import java.io.Serializable;

public class Client implements Serializable {
    @java.io.Serial
    private static final long serialVersionUID = 20261111558L;
    private final String _email;
    private String _name;
    private double _totalSpent = 0.00;

    public Client(String email, String name) {
        _email = email;
        _name = name;
    }

    public String accept(EntityVisitor visitor) {
        return visitor.visitClient(this);
    }

    public String getEmail() {
        return _email;
    }

    public String getName() {
        return _name;
    }

    public double getTotalSpent() {
        return _totalSpent;
    }

}
