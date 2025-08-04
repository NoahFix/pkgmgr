package pkgmgr;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Executor {
    public String m_stdout_str;
    public String m_stderr_str;
    public List<String> m_stdout_lines = new ArrayList<>();
    public Executor(String cmd, String... args) throws IOException, SubcommandFailedException {
        String[] command = new String[args.length + 1];
        command[0] = cmd;
        System.arraycopy(args, 0, command, 1, args.length);

        ProcessBuilder builder = new ProcessBuilder(command);
        Process process = builder.start();
        BufferedReader stdout = new BufferedReader(new InputStreamReader(process.getInputStream()));
        BufferedReader stderr = new BufferedReader(new InputStreamReader(process.getErrorStream()));
        StringBuilder stdout_str = new StringBuilder();
        StringBuilder stderr_str = new StringBuilder();
        String line;
        while ((line = stdout.readLine()) != null) {
            stdout_str.append(line);
            stdout_str.append("\n");
            m_stdout_lines.add(line);
        }
        while ((line = stderr.readLine()) != null) {
            stderr_str.append(line);
            stderr_str.append("\n");
        }
        m_stdout_str = stdout_str.toString();
        m_stderr_str = stderr_str.toString();
        if (m_stdout_str.isEmpty()) {
            StringBuilder stringBuilder = new StringBuilder();
            for (String arg:command) {
                stringBuilder.append(arg).append(" ");
            }
            System.err.println(m_stderr_str);
            throw new SubcommandFailedException("Subcommand \"" + stringBuilder + "\" failed!");
        }
    }
}
