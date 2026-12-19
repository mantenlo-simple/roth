package com.roth.shell.util;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.roth.base.util.Data;

public class Shell {
	public static ShellOutput exec(String command) throws IOException {
		return exec(command, null, null);
	}
	
	public static ShellOutput exec(String command, Map<String,String> envp) throws IOException {
		return exec(command, envp, null);
	}
	
	public static ShellOutput exec(String command, String dir) throws IOException {
		return exec(command, null, dir);
	}
	
	public static ShellOutput exec(String command, Map<String,String> envp, String dir) throws IOException {
		ProcessBuilder builder = new ProcessBuilder().directory(new File(dir)).command(parseCommand(command));
		if (!Data.isEmpty(envp))
			builder.environment().putAll(envp);
		return new ShellOutput(builder.start());
	}
	
	public static String[] parseCommand(String command) {
        if (command == null || command.trim().isEmpty())
            return new String[0];
        List<String> arguments = new ArrayList<>();
        // Regex: Matches a quoted block with potential escaped characters OR non-whitespace blocks
        Pattern pattern = Pattern.compile("\"(?:[^\"\\\\]|\\\\.)*\"|\\S+");
        Matcher matcher = pattern.matcher(command);
        while (matcher.find()) {
            String token = matcher.group();
            // Case A: Token is a quoted string -> Strip outer quotes and unescape inner content
            if (token.startsWith("\"") && token.endsWith("\"") && token.length() >= 2) {
                String innerContent = token.substring(1, token.length() - 1);
                // Unescape \" to " and \\ to \
                String unescaped = innerContent.replace("\\\"", "\"").replace("\\\\", "\\");
                arguments.add(unescaped);
            } 
            // Case B: Token is an unquoted standard argument
            else
                arguments.add(token);
        }
        return arguments.toArray(new String[0]);
    }
}
