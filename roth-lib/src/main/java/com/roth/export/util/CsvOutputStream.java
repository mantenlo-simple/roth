package com.roth.export.util;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class CsvOutputStream implements Closeable {
	private char delimiter;
	private char quote;
	private Charset charset;
	private OutputStream output;
	private boolean hasRecords;
	
	/**
	 * Open output stream assuming the UTF-8 charset.
	 * @param output
	 */
	public CsvOutputStream(OutputStream output) {
		this(output, false);
	}
	
	/**
	 * Open output stream with the specified charset.
	 * @param output
	 * @param charset
	 */
	public CsvOutputStream(OutputStream output, Charset charset) {
		this(output, charset, false);
	}
	
	/**
	 * Open output stream assuming the UTF-8 charset.
	 * @param output
	 * @param append
	 */
	public CsvOutputStream(OutputStream output, boolean append) {
		this(output, StandardCharsets.UTF_8, append);
	}
	
	/**
	 * Open output stream with the specified charset.
	 * @param output
	 * @param charset
	 * @param append
	 */
	public CsvOutputStream(OutputStream output, Charset charset, boolean append) {
		this.output = output; 
		this.charset = charset;
		delimiter = ',';
		quote = '"';
		hasRecords = append;
	}
	
	/**
	 * Get the currently set delimiter.
	 * @return
	 */
	public char getDelimiter() { return delimiter; }
	/**
	 * Set the delimiter (default ',').
	 * @param delimiter
	 */
	public void setDelimiter(char delimiter) { this.delimiter = delimiter; }
	
	/**
	 * Get the currently set quotation character.
	 * @return
	 */
	public char getQuote() { return quote; }
	/**
	 * Set the quotation character (default '"').
	 * @param quote
	 */
	public void setQuote(char quote) { this.quote = quote; }
	
	/**
	 * Write a CsvRecord to the stream.
	 * @param record
	 * @throws IOException
	 */
	public void write(CsvRecord record) throws IOException {
		record.setDelimiter(delimiter);
		record.setQuote(quote);
		if (hasRecords)
			output.write("\n".getBytes(charset));
		output.write(record.toString().getBytes(charset));
		hasRecords = true;
	}
	
	/**
	 * Write a CsvProvider to the stream.
	 * @param object
	 * @throws IOException
	 */
	public void write(CsvProvider object) throws IOException {
		write(object.toCsv());
	}

	/**
	 * Close the stream.
	 */
	@Override
	public void close() throws IOException {
		output.close();
		hasRecords = false;
	}
}
