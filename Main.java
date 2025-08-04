package pkgmgr;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        try {
            if (args.length == 0) {
                Pkgmgr.introduction();
            }
            CmdParser parser = new CmdParser(args);
            if (parser.map.isEmpty()) {
                System.err.println("Please provide available arguments!");
                System.exit(-1);
            }
            for (Map.Entry<String, String> kv:parser.map.entrySet()) {
                String key = kv.getKey();
                switch (key) {
                    case "list":
                        Pkgmgr.listAll();
                        break;
                    case "remove":
                        Pkgmgr.remove(kv.getValue());
                        break;
                    case "files":
                        Pkgmgr.subcommand_files(kv.getValue());
                        break;
                    case "detail":
                        Pkgmgr.detail(kv.getValue());
                        break;
                    default:
                        System.err.println("Unknown argument " + key);
                        System.exit(-1);
                }
            }
        } catch (Exception e) {
            System.out.println("Main process failed!");
            System.err.println(e.getMessage());
            System.exit(-1);
        }

    }
}
