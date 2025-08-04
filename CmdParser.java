package pkgmgr;

import java.util.HashMap;
import java.util.Map;

public class CmdParser {
    public Map<String, String> map = HashMap.newHashMap(1);
    public CmdParser(String[] cmdArgs) {
        boolean isLastStringKey = false;
        String lastKeyName = null;
        for (String arg:cmdArgs) {
            if (arg.startsWith("--")) {
                String key = arg.substring(2);
                map.put(key, "");
                lastKeyName = key;
                isLastStringKey = true;
            } else if (arg.startsWith("-") && (arg.charAt(1) != '-')) {
                String key = arg.substring(1);
                map.put(key, "");
                lastKeyName = key;
                isLastStringKey = true;
            } else {
                if (isLastStringKey) {
                    map.replace(lastKeyName, arg);
                    isLastStringKey = false;
                }
            }
        }
    }
}
