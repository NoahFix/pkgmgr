package pkgmgr;

public class SubcommandFailedException extends Exception {
    public SubcommandFailedException(String what) {
        super(what);
    }
}
