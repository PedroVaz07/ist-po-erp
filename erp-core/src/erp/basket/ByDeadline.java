package erp.basket;

import java.util.ArrayList;
import java.util.List;

import erp.purchase.PurchaseLine;

/**
 * Split strategy PRAZO: the lines whose delivery time is at most the average go
 * together in one order; each of the others goes in an order of its own.
 */
public class ByDeadline implements SplitStrategy {

    @java.io.Serial
    private static final long serialVersionUID = 202610121430L;

    /** @see erp.basket.SplitStrategy#getName() */
    @Override
    public String getName() {
        return "PRAZO";
    }

    /** @see erp.basket.SplitStrategy#split(List) */
    @Override
    public List<List<PurchaseLine>> split(List<PurchaseLine> lines) {
        List<List<PurchaseLine>> result = new ArrayList<>();

        int sum = 0;
        for (PurchaseLine line : lines) {
            sum += line.getProduct().getEta();
        }
        double average = (double) sum / lines.size();

        List<PurchaseLine> fast = new ArrayList<>();
        for (PurchaseLine line : lines) {
            if (line.getProduct().getEta() <= average) {
                fast.add(line);
            } else {
                result.add(List.of(line));
            }
        }
        if (!fast.isEmpty()) {
            result.add(fast);
        }
        return result;
    }
}
