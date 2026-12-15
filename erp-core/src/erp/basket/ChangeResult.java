package erp.basket;

/** The result of changing the units of a product in a basket. */
public class ChangeResult {

    /** What happened. */
    private final ChangeOutcome _outcome;

    /** The units the product's line has after the change. */
    private final int _lineUnits;

    /**
     * @param outcome   what happened.
     * @param lineUnits the units the product's line has after the change.
     */
    public ChangeResult(ChangeOutcome outcome, int lineUnits) {
        _outcome = outcome;
        _lineUnits = lineUnits;
    }

    /** @return what happened. */
    public ChangeOutcome getOutcome() {
        return _outcome;
    }

    /** @return the units the product's line has after the change. */
    public int getLineUnits() {
        return _lineUnits;
    }
}
