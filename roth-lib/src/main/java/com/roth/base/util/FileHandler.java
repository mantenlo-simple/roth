package com.roth.base.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.lang.reflect.InvocationTargetException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.roth.base.log.Log;
import com.roth.export.util.JsonUtil;

import jakarta.servlet.ServletContext;

/**
 * A utility class for handling file operations uniformly in different contexts (file system, classpath, servlet context).
 */
public class FileHandler {
	private static final int TYPE_FILE_SYSTEM = 1;
	private static final int TYPE_CLASSPATH = 2;
	private static final int TYPE_SERVLET_CONTEXT = 3;
	
	private ServletContext servletContext;
	private Class<?> classContext;
	private int contextType = TYPE_FILE_SYSTEM;
	
	public FileHandler() {
		contextType = TYPE_FILE_SYSTEM;
	}
	
	public FileHandler(ServletContext context) {
		servletContext = context;
		contextType = TYPE_SERVLET_CONTEXT;
	}
	
	public FileHandler(Class<?> context) {
		classContext = context;
		if (context == null)
			return;
		contextType = TYPE_CLASSPATH;
	}
	
	/* ********************************************* */
	
	
	/**
	 * Check to see if a file exists in the context specified in the constructor.  If no context was specified, the path will be treated as a file system path.
	 * @param filename
	 * @return
	 */
	public boolean fileExists(String filename) {
		if (contextType == TYPE_SERVLET_CONTEXT)
			filename = servletContext.getRealPath(filename);
		if (contextType == TYPE_CLASSPATH)
			return classContext.getClassLoader().getResource(filename) != null;
		else
			return new File(filename).exists();
	}
	
	/**
	 * Get a list of files found at the specified path.  The path is relative to the context type specified in the constructor.
	 * If no context was specified, the path will be treated as a file system path.
	 * @param path
	 * @return
	 */
	public Set<String> listFiles(String path) {
		try {
			if (contextType == TYPE_CLASSPATH)
				return getFileList(path, classContext);
			else // TYPE_FILE_SYSTEM or TYPE_SERVLET_CONTEXT;  If context is null, it will be treated as TYPE_FILE_SYSTEM and the path will be treated as a file system path.
				return getFileList(servletContext, path);
		}
		catch (Exception e) {
			Log.logException(e, null);
		}
		return null;
	}
		
	/**
	 * Read the contents of a text file, assuming the UTF-8 charset.
	 * @param filename the name (and path) of the text file
	 * @return the contents of the file
	 * @throws IOException 
	 */
	public String readTextFile(String filename) throws IOException {
		return readTextFile(filename, StandardCharsets.UTF_8);
	}
	
	/**
	 * Read the contents of a text file using the given charset.
	 * @param filename the name (and path) of the text file
	 * @param charset the charset the file is expected to use.
	 * @return the contents of the file
	 * @throws IOException 
	 */
	public String readTextFile(String filename, Charset charset) throws IOException {
		// If the context is a servlet context, we need to get the real path of the file.
		if (contextType == TYPE_SERVLET_CONTEXT)
			filename = servletContext.getRealPath(filename);
		// If the context is not a classpath, we can read the file directly from the file system.
		if (contextType != TYPE_CLASSPATH)
			return Files.readString(Path.of(filename), charset);	
		// Otherwise, we need to read the file from the classpath.
		InputStream is = classContext.getResourceAsStream(filename);
		if (is == null) 
			throw new IOException("Resource not found in classpath: %s.".formatted(filename));
		try (is; Scanner scanner = new Scanner(is, charset.name())) {
			return scanner.useDelimiter("\\A").hasNext() ? scanner.next() : "";
		}
	}

	/**
	 * Read the contents of a text file, assuming the UTF-8 charset.  If the file doesn't exist or an error occurs, then null is returned.
	 * @param filename the name (and path) of the text file
	 * @return the contents of the file
	 * @throws IOException 
	 */
	public String readTextFileQuiet(String filename) {
		try {
			return readTextFile(filename, StandardCharsets.UTF_8);
		}
		catch (IOException e) {
			return null;
		}
	}
	
	/**
	 * Read the contents of a text file in the servlet context.
	 * @param context
	 * @param filename
	 * @return
	 */
	public String readTextFileQuiet(String filename, Charset charset) {
		try {
			return readTextFile(filename, charset);
		} catch (IOException e) {
			// Eat the exception
			return null;
		}
	}
	
	/**
	 * Read the contents of a text file from the given offset, assuming the UTF-8 charset.  This cannot be used with a classpath context, as the classpath does not support random access to files.
	 * @param filename
	 * @param offset
	 * @return A RandomReadString which contains the string from offset to the end of the file, and the total bytes read.
	 * @throws IOException
	 */
	public RandomReadString readTextFile(String filename, long offset) throws IOException {
		return readTextFile(filename, offset, StandardCharsets.UTF_8);
	}
	
	/**
	 * Read the contents of a text file from the given offset.  This cannot be used with a classpath context, as the classpath does not support random access to files.
	 * @param filename
	 * @param offset
	 * @param charset
	 * @return A RandomReadString which contains the string from offset to the end of the file, and the total bytes read.
	 * @throws IOException
	 */
	public RandomReadString readTextFile(String filename, long offset, Charset charset) throws IOException {
		if (contextType == TYPE_CLASSPATH)
			throw new IOException("Cannot read a file from the classpath with an offset.");
		if (contextType == TYPE_SERVLET_CONTEXT)
			filename = servletContext.getRealPath(filename);
		try (RandomAccessFile file = new RandomAccessFile(filename, "r")) {
			file.seek(offset);
			byte[] buffer = new byte[8192];
			long totalBytesRead = 0;
			int bytesRead;
			StringBuilder content = new StringBuilder("");
			while ((bytesRead = file.read(buffer)) != -1) {
				content.append(new String(buffer, 0, bytesRead, charset));
				totalBytesRead += bytesRead;
			}
			return new RandomReadString(content.toString(), totalBytesRead, offset + totalBytesRead);
		}
	}

	/**
	 * Read a JSON object from a file and convert it to an object of the specified class.  If the file doesn't exist or an error occurs, then null is returned.
	 * The file is assumed to be in UTF-8 format.
	 * @param <T>
	 * @param filename
	 * @param clazz
	 * @return
	 */
	public <T> T readJsonObject(String filename, Class<T> clazz) {
		try {
			return JsonUtil.jsonToObj(readTextFile(filename), clazz);
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | IOException e) {
			Log.logException(e, null);
			return null;
		}
	}
	
	/**
	 * Read a JSON object from a file and convert it to an object of the specified class.  If the file doesn't exist or an error occurs, then null is returned.
	 * @param <T>
	 * @param filename
	 * @param charset
	 * @param clazz
	 * @return
	 */
	public <T> T readJsonObject(String filename, Charset charset,  Class<T> clazz) {
		try {
			return JsonUtil.jsonToObj(readTextFile(filename, charset), clazz);
		} catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | IOException e) {
			Log.logException(e, null);
			return null;
		}
	}
	
	/**
	 * Write a string to a file.  This assumes the UTF-8 charset.  
	 * If the context is a servlet context, the file will be written to the real path of the servlet context.
	 * If the context is a classpath, an IOException will be thrown, as writing to the classpath is not supported.
	 * @param filename
	 * @param content
	 * @throws IOException
	 */
	public void writeTextFile(String filename, String content) throws IOException {
		writeTextFile(filename, content, StandardCharsets.UTF_8, false);
	}
	
	/**
	 * Append a string to a file.  This assumes the UTF-8 charset.  
	 * If the context is a servlet context, the file will be written to the real path of the servlet context.
	 * If the context is a classpath, an IOException will be thrown, as writing to the classpath is not supported.
	 * * @param filename
	 * @param content
	 * @param append
	 * @throws IOException
	 */
	public void writeTextFile(String filename, String content,  boolean append) throws IOException {
		writeTextFile(filename, content, StandardCharsets.UTF_8, append);
	}
	
	/**
	 * Write a string to a file.  If the context is a servlet context, the file will be written to the real path of the servlet context.
	 * If the context is a classpath, an IOException will be thrown, as writing to the classpath is not supported.
	 * @param filename
	 * @param content
	 * @param charset
	 * @throws IOException
	 */
	public void writeTextFile(String filename, String content, Charset charset) throws IOException {
		writeTextFile(filename, content, charset, false);
	}
	
	/**
	 * Append a string to a file.  If the context is a servlet context, the file will be written to the real path of the servlet context.  
	 * If the context is a classpath, an IOException will be thrown, as writing to the classpath is not supported.
	 * @param filename
	 * @param content
	 * @param charset
	 * @param append
	 * @throws IOException
	 */
	public void writeTextFile(String filename, String content, Charset charset,  boolean append) throws IOException {
		if (contextType == TYPE_SERVLET_CONTEXT)
			filename = servletContext.getRealPath(filename);
		if (contextType != TYPE_CLASSPATH)
			Files.writeString(Path.of(filename), content, charset, append ? StandardOpenOption.APPEND : StandardOpenOption.CREATE);
		throw new IOException("Cannot write to a file in the classpath.");
	}
	
	/**
	 * Write an object to a file as JSON.  This assumes the UTF-8 charset.  
	 * If the context is a servlet context, the file will be written to the real path of the servlet context.
	 * If the context is a classpath, an IOException will be thrown, as writing to the classpath is not supported.
	 * @param filename
	 * @param obj
	 * @throws IOException
	 * @throws InvocationTargetException
	 * @throws IllegalAccessException
	 */
	public void writeJsonObject(String filename, Object obj) throws IOException, InvocationTargetException, IllegalAccessException {
		writeTextFile(filename, JsonUtil.objToJson(obj), StandardCharsets.UTF_8, false);
	}
	
	/**
	 * Write an object to a file as JSON.  If the context is a servlet context, the file will be written to the real path of the servlet context.
	 * If the context is a classpath, an IOException will be thrown, as writing to the classpath is not supported.
	 * @param filename
	 * @param obj
	 * @param charset
	 * @throws IOException
	 * @throws InvocationTargetException
	 * @throws IllegalAccessException
	 */
	public void writeJsonObject(String filename, Object obj, Charset charset) throws IOException, InvocationTargetException, IllegalAccessException {
		writeTextFile(filename, JsonUtil.objToJson(obj), charset, false);
	}
	
	/*
	 * TODO: Implement the following methods:
	 * 
	 * Additional text file read/write methods:
	 * - void readTextFile(String path, OutputStream outputStream);
	 * - void readTextFile(String path, OutputStream outputStream, Charset charset);
	 * - void writeTextFile(String path, InputStream inputStream);
	 * - void writeTextFile(String path, InputStream inputStream, Charset charset);
	 * 
	 * Binary file read/write methods:
	 * - byte[] readBinaryFile(String path);
	 * - void writeBinaryFile(String path, byte[] data);
	 * - void readBinaryFile(String path, OutputStream outputStream);
	 * - void writeBinaryFile(String path, InputStream inputStream);
	 * - void readEncryptedBinaryFile(String path, OutputStream outputStream, String key);
	 * - void writeEncryptedBinaryFile(String path, InputStream inputStream, String key);
	 */
	
	public byte[] readBinaryFile(String filepath) {
		if (contextType == TYPE_SERVLET_CONTEXT)
			filepath = servletContext.getRealPath(filepath);
		if (contextType == TYPE_CLASSPATH) {
			try (InputStream is = classContext.getResourceAsStream(filepath)) {
				if (is == null) return null;
				return is.readAllBytes();
			} catch (IOException e) {
				Log.logException(e, null);
				return null;
			}
		}
		try {
			return Files.readAllBytes(Path.of(filepath));
		} catch (IOException e) {
			Log.logException(e, null);
			return null;
		}
	}
	
	public void readBinaryFile(String filepath, OutputStream outputStream) throws IOException {
		if (contextType == TYPE_SERVLET_CONTEXT)
			filepath = servletContext.getRealPath(filepath);
		if (contextType == TYPE_CLASSPATH) {
			try (InputStream is = classContext.getResourceAsStream(filepath)) {
				if (is == null) throw new IOException("File not found in classpath: " + filepath);
				is.transferTo(outputStream);
			}
		} else {
			try (InputStream is = Files.newInputStream(Path.of(filepath))) {
				is.transferTo(outputStream);
			}
		}
	}
	
	public void readEncryptedBinaryFile(String filepath, OutputStream outputStream, String key, int ivSize, int tagSizeBits) throws IOException {
		byte[] iv = StreamCryptography.generateRandomBytes(ivSize);
		if (contextType == TYPE_SERVLET_CONTEXT)
			filepath = servletContext.getRealPath(filepath);
		if (contextType == TYPE_CLASSPATH) {
			try (InputStream inputStream = classContext.getResourceAsStream(filepath)) {
				if (inputStream == null) throw new IOException("File not found in classpath: " + filepath);
				StreamCryptography.decryptAesGcmStream(inputStream, outputStream, key.getBytes(), iv, TYPE_CLASSPATH);
			}
		} else {
			try (InputStream inputStream = Files.newInputStream(Path.of(filepath))) {
				StreamCryptography.decryptAesGcmStream(inputStream, outputStream, key.getBytes(), iv, TYPE_CLASSPATH);
			}
		}
	}
	
	public void writeBinaryFile(String filepath, byte[] data) throws IOException {
		if (contextType == TYPE_SERVLET_CONTEXT)
			filepath = servletContext.getRealPath(filepath);
		if (contextType == TYPE_CLASSPATH)
			throw new IOException("Cannot write to a file in the classpath.");
		Files.write(Path.of(filepath), data);
	}
	
	public void writeEncryptedBinaryFile(String filepath, InputStream inputStream, String key, int ivSize, int tagSizeBits) throws IOException {
		byte[] iv = StreamCryptography.generateRandomBytes(ivSize);
		if (contextType == TYPE_SERVLET_CONTEXT)
			filepath = servletContext.getRealPath(filepath);
		if (contextType == TYPE_CLASSPATH)
			throw new IOException("Cannot write to a file in the classpath.");
		try (OutputStream outputStream = Files.newOutputStream(Path.of(filepath))) {
			StreamCryptography.encryptAesGcmStream(inputStream, outputStream, key.getBytes(), iv, tagSizeBits);
		}
	}
	
	/**
	 * Get a list of files found at the specified path.
	 * @param path
	 * @return
	 * @throws IOException
	 */
	protected static Set<String> getFileList(ServletContext context, String path) throws IOException {
		if (context != null)
			path = context.getRealPath(path);
		try (Stream<Path> stream = Files.list(Paths.get(path))) {
			return stream
			  .filter(file -> !Files.isDirectory(file))
			  .map(Path::getFileName)
			  .map(Path::toString)
			  .collect(Collectors.toSet());
		}
	}
	
	/**
	 * Get a list of files found at the specified path.
	 * @param path
	 * @return
	 * @throws IOException
	 * @throws URISyntaxException 
	 */
	protected static Set<String> getFileList(String path, Class<?> contextClass) throws IOException, URISyntaxException {
		if (path == null) return Collections.emptySet();
		String normalizedPath = path.startsWith("/") ? path.substring(1) : path;
		URL url = contextClass.getClassLoader().getResource(normalizedPath);
		if (url == null)
			return Collections.emptySet();
		URI uri = url.toURI();
		Path myPath;
		FileSystem fs = null;
		try {
			if ("jar".equals(uri.getScheme())) {
				try {
					fs = FileSystems.newFileSystem(uri, Collections.emptyMap());
				} catch (java.nio.file.FileSystemAlreadyExistsException e) {
					fs = FileSystems.getFileSystem(uri);
				}
				myPath = fs.getPath(normalizedPath);
			} else {
				myPath = Paths.get(uri);
			}

			// Use Files.list to get direct children (depth = 1)
			try (Stream<Path> list = Files.list(myPath)) {
				return list
						.filter(Files::isRegularFile)
						.map(p -> p.getFileName().toString())
						.collect(Collectors.toSet());
			}
		} finally {
			// Close only the FS we explicitly created (getFileSystem() returns an existing FS we shouldn't close)
			if (fs != null) {
				try {
					fs.close();
				} catch (IOException ignored) {
					// optional: log if needed
				}
			}
		}
	}
}
