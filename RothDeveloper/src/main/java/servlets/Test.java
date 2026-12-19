package servlets;

import java.io.ByteArrayInputStream;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

import com.roth.base.util.Data;
import com.roth.base.util.Data.Pad;
import com.roth.comm.util.Email;
import com.roth.export.util.JsonUtil;
import com.roth.jdbc.meta.model.Table;
import com.roth.jdbc.meta.model.TableInfoBean;
import com.roth.jdbc.meta.util.MetaProcessor;
import com.roth.jdbc.meta.util.MetaUtil;
import com.roth.jdbc.meta.util.MySqlProcessor;
import com.roth.servlet.ActionServlet;

import jakarta.servlet.Servlet;
import jakarta.servlet.annotation.WebServlet;

/**
 * Servlet implementation class Test
 */
@WebServlet("/Test/*")
public class Test extends ActionServlet implements Servlet {
	private static final long serialVersionUID = 1L;

	private static final String CODEX = "ORBC9MA6qwdy5KIFfevcGmaLxJtUTjNhkX34SguiQb7z28Z1noWHDEr0slPV";
	
	private String encodeId(Long id) {
		if (id == null)
			return null;
		long i = id;
		StringBuilder result = new StringBuilder("");
		while (i > 0) {
			Long x = i % 62;
			result.append(CODEX.charAt(x.intValue()));
			i = i / 62;
		}
		return result.reverse().toString();
	}
	
	private Long decodeId(String id) {
		if (id == null)
			return null;
		long result = 0;
		for (char c : id.toCharArray()) {
			result = result * 62 + CODEX.indexOf(c);
		}
		return result;
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	public String testCodex(ActionConnection conn) throws Exception {
		Long x = 35L;
		for (int i = 0; i < 10; i++) {
			String ex = encodeId(x);
			conn.println("Original: %d".formatted(x));
			conn.println("Encoded: %s".formatted(ex));
			conn.println("Decoded: %d".formatted(decodeId(ex)));
			x = ThreadLocalRandom.current().nextLong(1, 501);
		}
		
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	public String testEmail(ActionConnection conn) throws Exception {
		Email email = new Email();
		String from = "sys.test@ice-brook.com";
		String to = "james.payne@ice-brook.com";
		String subject = "Test Email";
		String body = "This is a test email to make sure it works.";
		
		// baof chcp yrvo dyqv
		
		email.sendEmail(from, to, subject, body);
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	public String begin(ActionConnection conn) throws Exception {
		/*
		ShellOutput output = Shell.exec("notepad.exe");
		
		conn.println("Exit Code: " + output.getExitCode());
		conn.println("\nStandard Out: " + output.getStdOut());
		conn.println("\nError Out: " + output.getStdErr());
		*/
		
		String x = "27668cf5-b7f3-409f-a830-f864d4ad6a70";
		String c1 = "(&4sV'3((!$)Q\"%@=\"`8V@U~QHV#BQ#Ta&Uf'%g'~hQ&4TV~'{~'$^HS,D$T2{~Z&{#g(~W\"7FR.R{$(";
		String c2 = "_&)'V'H((Z$)^a%5T\"Y#VcX~QTV#WQ#&G&_h'Te'~XQ&[TVR|{!^$CISYe$TO{~Y&{9W(jC\"9CR1D{$1";
		String c3 = "l&6iV'!((%$)_^%EG\">!V>`~Q~V#~Q#Ty&3e'tS'~aQ&YTVgN{~C$h(Sdt$TW{~\"&{%((\"D\"?aR7={$a";
		
		conn.println("x: " + x);
		conn.println("x.hashCode: " + x.hashCode());
		conn.println("c1: " + c1);
		conn.println("Decode of c1:\n   " + Data.decrypt(c1, x.hashCode()));
		conn.println("x: " + x);
		conn.println("c2: " + c2);
		conn.println("Decode of c2:\n   " + Data.decrypt(c2, x.hashCode()));
		conn.println("x: " + x);
		conn.println("c2: " + c3);
		conn.println("Decode of c3:\n   " + Data.decrypt(c3, x.hashCode()));
		conn.println("x: " + x);
		return SUCCESS;
	}
	
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "prototype.jsp") })
	public String prototype(ActionConnection conn) throws Exception {
		
		return SUCCESS;
	}

	@Action(responses = { @Response(name = SUCCESS) })
	public String testAll(ActionConnection conn) throws Exception {
		conn.println("All Works");
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	@MethodSecurity(methods = GET)
	public String testGet(ActionConnection conn) throws Exception {
		conn.println("GET Works");		
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	@MethodSecurity(methods = { GET, POST })
	public String testGetPost(ActionConnection conn) throws Exception {
		conn.println("GET/POST Works");		
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	@MethodSecurity(methods = { POST })
	public String testPost(ActionConnection conn) throws Exception {
		conn.println("POST Works");		
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	@MethodSecurity(methods = { DELETE })
	public String testDelete(ActionConnection conn) throws Exception {
		conn.println("DELETE Works");		
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	@MethodSecurity(methods = { PUT })
	public String testPut(ActionConnection conn) throws Exception {
		conn.println("PUT Works");		
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	@MethodSecurity(roles = "Authenticated", methods = GET)
	public String testGetRole(ActionConnection conn) throws Exception {
		conn.println("GET With Role Works");		
		return SUCCESS;
	}
	
	
	@Action(responses = { @Response(name = SUCCESS) })
	public String testHex(ActionConnection conn) throws Exception {
		int red = conn.getInteger("red", 0);
		int green = conn.getInteger("green", 0);
		int blue = conn.getInteger("blue", 0);
		double opacity = conn.getDouble("opacity", 1.0);
		
		int adjOpacity = (int)Math.round(255 * opacity);
		boolean isSch = sch(red) && sch(green) && sch(blue) && sch(adjOpacity);
		String result = "#" + hex(red, isSch) + hex(green, isSch) + hex(blue, isSch);
		if (opacity < 1.0)
			result += hex(adjOpacity, isSch);
		conn.println(result);
		
		return SUCCESS;
	}
	
	private boolean sch(int value) {
		return value % 17 == 0;
	}
	private String hex(int value, boolean single) {
		String h = Integer.toHexString(single ? value / 17 : value);
		return single ? h : Data.pad(h, '0', 2, Pad.LEFT);
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	public String testDigest(ActionConnection conn) throws Exception {
		String source = "Password";
		conn.println(hash(source, "SHA-256"));
		conn.println(hash(source, "SHA-512"));
		conn.println(hash(source, "SHA3-512"));
		return SUCCESS;
	}
	
	private String hash(String source, String algorithm) {
		long start = System.nanoTime();
		String digested = Data.digest(source, algorithm);
		if ("SHA3-512".equals(algorithm))
			digested += Data.digest("" + source.hashCode(), "SHA3-512");
		long runtime = System.nanoTime() - start;
		return String.format("%s: %s %d nanoseconds", algorithm, digested, runtime);
	}

	@Action(responses = { @Response(name = SUCCESS) })
	public String testColor(ActionConnection conn) throws Exception {
		String item = """
        <div class="test" style="background: $1;"></div>
        """;
/*
		String palettes = "BERRY<div class=\"break\"></div>";
		for (Color color : Palette.getBerry())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
					"BRIGHT<div class=\"break\"></div>";
		for (Color color : Palette.getBright())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
					"BRIGHT_PASTEL<div class=\"break\"></div>";
		for (Color color : Palette.getBrightPastel())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
					"CHOCOLATE<div class=\"break\"></div>";
		for (Color color : Palette.getChocolate())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
					"EARTH<div class=\"break\"></div>";
		for (Color color : Palette.getEarth())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
				 	"EXCEL<div class=\"break\"></div>";
		for (Color color : Palette.getExcel())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
					"FIRE<div class=\"break\"></div>";
		for (Color color : Palette.getFire())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
			 	 	"GRAY_SCALE<div class=\"break\"></div>";
		for (Color color : Palette.getGrayScale())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
		 	 	 	"LIGHT<div class=\"break\"></div>";
		for (Color color : Palette.getLight())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
	 	 	 	 	"PASTEL<div class=\"break\"></div>";
		for (Color color : Palette.getPastel())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
 	 	 	 		"SEA_GREEN<div class=\"break\"></div>";
		for (Color color : Palette.getSeaGreen())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
	 	 	 		"SEMI_TRANSPARENT<div class=\"break\"></div>";
		for (Color color : Palette.getSemiTransparent())
			palettes += item.replace("$1", color.toHexa());
		palettes += "<div class=\"break\"></div>" +
 	 	 		"ALT_GRAYSCALE<div class=\"break\"></div>";
		for (int i = 0; i < 16; i++)
			palettes += item.replace("$1", "#" + Integer.toHexString(i) + Integer.toHexString(i) + Integer.toHexString(i));
	
		String page = """
                <!DOCTYPE html>
                <html>
                    <head>
                        <style type = "text/css">
                            .test {
                                float: left; 
                                width: 20px; 
                                height: 20px;
                                border: 2px solid #444;
                                margin-right: 6px;
                            }
                            .break {
                                clear: both;
                                height: 6px;
                            }
                        </style>
                    </head>
                    <body>
                        $1
                    </body>
                </html>
                """
				.replace("$1", palettes);
		
		conn.getResponse().setContentType("text/html");
		conn.print(page);
		*/
		return SUCCESS;
	}
	
	@Action(responses = @Response(name = SUCCESS))
	public String testSubPath(ActionConnection conn) throws Exception {
		conn.println("String(0): " + conn.getSubPath().getString(0));
		conn.println("Long(1): " + conn.getSubPath().getLong(1));
		conn.println("LocalDateTime(2): " + conn.getSubPath().getLocalDateTime(1));
		return SUCCESS;
	}

	interface LabeledEnum {
		String getLabel();		
	}
	
	enum TryMe implements LabeledEnum {
		ONE ("text.one"), 
		TWO ("text.two"), 
		THREE ("text.three");
		
		private String label;
		
		private TryMe(String label) {
			this.label = label;
		}
		
		@Override
		public String getLabel() { return label; }
	}
	
	@Action(responses = @Response(name = SUCCESS))
	public String testEnum(ActionConnection conn) throws Exception {
		conn.printJson(getEnumMap(TryMe.class));		
		return SUCCESS;
	}
	
	private static <E extends Enum<?>> Map<String,String> getEnumMap(Class<E> c) {
		Map<String,String> result = new LinkedHashMap<>();
		for (E e : c.getEnumConstants()) {
			String label = "<not found>";
			if (e instanceof LabeledEnum) {
				label = ((LabeledEnum)e).getLabel();				
			}
			result.put(e.name(), label);
		}
		return result;
	}
	
	@Action(responses = @Response(name = SUCCESS))
	public String exportMeta(ActionConnection conn) throws Exception {
		String schema = conn.getString("schema");
		String path = "/development/roth-schema";
		MetaUtil util = new MetaUtil("roth");
		MetaProcessor proc = new MySqlProcessor();
		for (TableInfoBean tableInfo : util.getTables(schema)) {
			Table table = proc.toTable(tableInfo, "roth");
			String filepath = "%s/%s.json".formatted(path, table.getName());
			String json = JsonUtil.objToJson(table, true);
			try (ByteArrayInputStream stream = new ByteArrayInputStream(json.getBytes())) {
				Data.writeFile(filepath, stream);
			}
		}
		return SUCCESS;
	}
	
	@Action(responses = @Response(name = SUCCESS))
	public String testEdit(ActionConnection conn) throws Exception {
		String sun = conn.getString("sun");
		String sun2 = conn.getString("sun2");
		String code = conn.getString("code");
		
		conn.println(sun);
		conn.println(sun2);
		conn.println(code);
		return SUCCESS;
	}
}
