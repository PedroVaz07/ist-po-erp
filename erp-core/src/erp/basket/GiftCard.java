package erp.basket;

/** Gift card (CARTAO_OFERTA): 1 euro and no extra time. */
public class GiftCard extends AdditionalService {

    @java.io.Serial
    private static final long serialVersionUID = 202610121558L;

    /**
     * @param inner the services added before this one (null if none).
     */
    public GiftCard(AdditionalService inner) {
        super(inner);
    }

    @Override
    public String getKey() {
        return "CARTAO_OFERTA";
    }

    @Override
    public int getCost() {
        return 1;
    }

    @Override
    public int getTime() {
        return 0;
    }

    @Override
    public AdditionalService wrap(AdditionalService inner) {
        return new GiftCard(inner);
    }
}
