package erp.basket;

/** Gift wrapping (EMBRULHO): 2 euros and 1 extra day. */
public class Wrap extends AdditionalService {

    @java.io.Serial
    private static final long serialVersionUID = 202610121557L;

    /**
     * @param inner the services added before this one (null if none).
     */
    public Wrap(AdditionalService inner) {
        super(inner);
    }

    @Override
    public String getKey() {
        return "EMBRULHO";
    }

    @Override
    public int getCost() {
        return 2;
    }

    @Override
    public int getTime() {
        return 1;
    }

    @Override
    public AdditionalService wrap(AdditionalService inner) {
        return new Wrap(inner);
    }
}
