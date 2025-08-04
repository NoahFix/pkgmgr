package pkgmgr;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class Pkgmgr {
    public static void introduction() {
        System.out.println("pkgmgr for macOS, a better application to manger installers");
        System.out.println("use --list for a detailed list of installed pkgs");
        System.out.println("use --remove <pkg name> to remove all files of a pkg(note that FOLDERS won't be removed!)");
        System.out.println("use --detail <pkg name> to show detailed information of a pkg");
        System.out.println("use --files <pkg name> to show installed files of the pkg");
    }

    public static void listAll() throws IOException, SubcommandFailedException {
        Executor executor = new Executor("pkgutil", "--pkgs");
        System.out.println(executor.m_stdout_str);
    }

    public static void detail(String name) throws IOException, SubcommandFailedException {
        Executor executor = new Executor("pkgutil", "--pkg-info", name);
        System.out.println(executor.m_stdout_str);
        for (String term:executor.m_stdout_lines) {
            String[] kv = term.split(":");
            if (kv[0].equals("install-time")) {
                String timestamp = kv[1].trim();
                Executor executor1 = new Executor("date", "-r", timestamp);
                System.out.println("Installed time: " + executor1.m_stdout_str);
            }
        }
    }

    public static void subcommand_files(String name) throws IOException, SubcommandFailedException {
        String[] pkgFiles = files(name);
        if (pkgFiles == null) {
            return;
        }
        BigInteger totalSizeInBytes = BigInteger.valueOf(0);
        int fileNum = 0;
        for (String path:pkgFiles) {
            fileNum++;
            File file = new File(path);
            System.out.println(path);
            totalSizeInBytes = totalSizeInBytes.add(BigInteger.valueOf(file.length()));
        }
        System.out.println("==================================");
        System.out.println(fileNum + " files.");
        int totalSizeInMB = totalSizeInBytes.divide(BigInteger.valueOf(1024*1024)).intValue();
        System.out.println(totalSizeInMB + " MiB");
    }

    public static String[] files(String name) throws IOException, SubcommandFailedException {
        Executor executor = new Executor("pkgutil", "--files", name);
        List<String> fileList = new ArrayList<>();
        String pkgLocation = null;
        Executor executor1 = new Executor("pkgutil", "--pkg-info", name);
        for (String term : executor1.m_stdout_lines) {
            String[] termContent = term.split(":");
            if (termContent[0].equals("location")) {
                if (termContent[1].equals(" "))
                    pkgLocation = "/";
                else
                    pkgLocation = "/" + termContent[1].trim();
                break;
            }
        }

        if (pkgLocation == null) {
            System.err.println("Failed to get file information of the pkg!");
            return null;
        }

        for (String filePath:executor.m_stdout_lines) {
            String absolutePath = pkgLocation + "/" + filePath;
            File file1 = new File(absolutePath);
            if (!file1.exists() || file1.isDirectory()) {
                continue;
            } else {
                fileList.add(absolutePath);
            }
        }

        return fileList.toArray(new String[0]);
    }
    public static void remove(String name) throws IOException, SubcommandFailedException {
        boolean failedUninstall = false;
        String[] fileToBeRemoved = files(name);
        if (fileToBeRemoved == null) {
            System.err.println("Failed to remove " + name + " !");
            return;
        }

        for (String filePath:fileToBeRemoved) {
            File file = new File(filePath);
            boolean success = file.delete();
            if (!success) {
                System.err.println("Failed to remove " + filePath);
                failedUninstall = true;
            } else {
                System.out.println("Remove " + filePath);
            }
        }
        if (!failedUninstall) {
            System.out.println(name + " has been successfully removed!");
        } else {
            System.err.println("Failed to remove " + name + " because some files can't be deleted!");
        }
    }
}
