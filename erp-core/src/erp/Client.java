package erp;

import java.io.Serializable;

import erp.basket.Basket;
import java.util.Map;
import java.util.TreeMap;

/** A client, identified by its e-mail address, with one basket per company where it buys. */
public class Client implements Serializable {
    @java.io.Serial
    private static final long serialVersionUID = 20261111558L;
    private final String _email;
    private final String _name;
    private double _totalSpent = 0.00;
    private final Map<Integer, Basket> _basketMap = new TreeMap<>();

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

    public Basket getBasket(Company company) {
        Basket basket = _basketMap.get(company.getId());
        if (basket == null) {
            basket = new Basket(this, company);
            _basketMap.put(company.getId(), basket);
        }
        return basket;
    }

}
