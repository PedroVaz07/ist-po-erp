package erp.basket;

/** The possible outcomes of changing the units of a product in a basket. */
public enum ChangeOutcome {
    /** The line now has a different number of units. */
    CHANGED,

    /** The line was removed, because it was left with no units. */
    REMOVED,

    /** Units were removed from a product that is not in the basket. */
    NOT_IN_BASKET,

    /** The company does not have enough units for the change. */
    NOT_ENOUGH_INVENTORY
}
