package erp;

import erp.exceptions.*;
import java.io.IOException;
import java.io.Serializable;
// FIXME maybe import classes

/** The whole ERP system: holds all the state and the domain logic. */
class Erp implements Serializable {

    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private int _day = 1;

    // FIXME maybe implement constructor

    public void advanceDays(int days) {
        if (days > 0) {
            _day = _day + days;
        }
    }

    public int getDay() {
        return _day;
    }

    // --- text file import --------------------------------------------------

    void importFile(String filename) throws UnrecognizedEntryException, IOException
    /* FIXME maybe other exceptions */ {
        // FIXME implement method
    }

}
