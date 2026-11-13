package erp;

import java.io.Serializable;

/** A company, which supplies products and is identified by a number. */
public class Company implements Serializable {
    @java.io.Serial
    private static final long serialVersionUID = 20261111558L;
    private final int _id;
    private String _name;

    public Company(int id, String name) {
        _id = id;
        _name = name;
    }

    public String accept(EntityVisitor visitor) {
        return visitor.visitCompany(this);
    }

    public int getId() {
        return _id;
    }

    public String getName() {
        return _name;
    }

}
