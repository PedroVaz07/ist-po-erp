package erp.basket;

import java.util.ArrayList;
import java.util.List;

import erp.purchase.PurchaseLine;

/** Split strategy UNICA: all the lines go in a single order. */
public class SingleOrder implements SplitStrategy {

    @java.io.Serial
    private static final long serialVersionUID = 202609121444L;

    /** @see erp.basket.SplitStrategy#getName() */
    @Override
    public String getName() {
        return "UNICA";
    }

    /** @see erp.basket.SplitStrategy#split(List) */
    @Override
    public List<List<PurchaseLine>> split(List<PurchaseLine> lines) {
        List<List<PurchaseLine>> result = new ArrayList<>();
        result.add(lines);
        return result;
    }
}
