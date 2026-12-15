package erp.basket;

import java.io.Serializable;
import java.util.List;

import erp.purchase.PurchaseLine;

/** A way of splitting a purchase's lines into orders (Strategy pattern). */
public interface SplitStrategy extends Serializable {

    /** @return the strategy's name (e.g., UNICA). */
    String getName();

    /**
     * @param lines the purchase's lines.
     * @return the lines of each order.
     */
    List<List<PurchaseLine>> split(List<PurchaseLine> lines);
}
