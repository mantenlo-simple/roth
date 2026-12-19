package com.roth.shell.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
//import java.io.OutputStream;
import java.io.Serializable;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.roth.base.log.Log;

public class ShellOutput implements Serializable {
	private static final long serialVersionUID = -2177541292362158673L;

	private int exitCode;
	private String stdOut;
	private String stdErr;
	
	private static class StreamConsumer implements Callable<String> {
        private final InputStream stream;

        public StreamConsumer(InputStream stream) {
            this.stream = stream;
        }

        @Override
        public String call() throws Exception {
            StringBuilder result = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream))) {
                String line;
                while ((line = reader.readLine()) != null)
                    result.append(line).append(System.lineSeparator());
            }
            return result.toString();
        }
    }
	
	public ShellOutput(Process process) {
		// OutputStream stdin = process.getOutputStream ();
		try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
			Future<String> stdOutFuture = executor.submit(new StreamConsumer(process.getInputStream()));
			Future<String> stdErrFuture = executor.submit(new StreamConsumer(process.getErrorStream()));
			 
			exitCode = process.waitFor();
			 
			stdOut = stdOutFuture.get();
			stdErr = stdErrFuture.get();
		}
		catch (Exception e) {
			exitCode = -1;
			stdOut = null;
			stdErr = e.getMessage();
			Log.logException(e, null);
		}
	}
	
	public int getExitCode() { return exitCode; }
	public String getStdOut() { return stdOut; }
	public String getStdErr() { return stdErr; }
}
