package erp.app.main;

import erp.ErpManager;
import erp.app.exceptions.FileOpenFailedException;
import erp.exceptions.UnavailableFileException;
import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Replaces the current state of the application with the state previously saved
 * to a
 * file. Asks for the file name.
 */
class DoOpenFile extends Command<ErpManager> {

    DoOpenFile(ErpManager receiver) {
        super(Label.OPEN_FILE, receiver);
    }

    @Override
    protected final void execute() throws CommandException {
        if (_receiver.hasChanges() && Form.confirm(Prompt.saveBeforeExit())) {
            new DoSaveFile(_receiver).execute();
        }
        try {
            _receiver.load(Form.requestString(Prompt.openFile()));
        } catch (UnavailableFileException e) {
            throw new FileOpenFailedException(e);
        }
    }

}