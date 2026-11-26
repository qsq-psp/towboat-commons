package mujica.xml;

import mujica.reflect.modifier.CodeHistory;
import mujica.text.sanitizer.EntityEscapeAppender;
import mujica.text.sequence.ArrayRepeatCharSequence;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.ext.DefaultHandler2;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@CodeHistory(date = "2023/4/27", project = "bloom", name = "SaxReaderTest")
@CodeHistory(date = "2023/10/12", project = "ioio", name = "XmlToHtml")
@CodeHistory(date = "2023/11/10", project = "BoardMaster", name = "XmlToHtml")
@CodeHistory(date = "2023/11/19", project = "nettyon", name = "XmlToHtml")
@CodeHistory(date = "2024/2/11", project = "LeetInAction", name = "XmlToHtml")
@CodeHistory(date = "2026/11/5")
public class XmlToHtmlHandler2 extends DefaultHandler2 {

    private static final Logger LOGGER = LoggerFactory.getLogger(XmlToHtmlHandler2.class);

    @NotNull
    final EntityEscapeAppender appender = (new EntityEscapeAppender()).putBR().putSuperscript();

    @NotNull
    final PrintStream html;

    public XmlToHtmlHandler2(@NotNull PrintStream html) {
        super();
        this.html = html;
    }

    public void startHtml(@NotNull String title) {
        html.println("<!DOCTYPE html>");
        html.print("<html lang=\"en\"><head><meta charset=\"UTF-8\"><title>");
        html.print(title);
        html.println("</title><style>table{border-collapse:collapse;}th,td{padding:1px 5px;border:1px solid gray;}</style></head>");
        html.println("<body>");
    }

    public void endHtml() {
        html.println("</body></html>");
        html.flush();
        html.close();
    }

    @Override
    public void startDocument() {
        html.println("<table><thead><tr><th>event</th><th>URI</th><th>localName</th><th>qName</th><th>type</th><th>value</th></tr></thead><tbody>");
    }

    @Override
    public void endDocument() {
        html.println("</tbody></table>");
    }
    @Override
    public void startPrefixMapping(String prefix, String uri) {
        html.print("<tr class=\"ContentHandler\"><td>startPrefixMapping</td><td>");
        html.print(uri);
        html.print("</td><td></td><td>");
        html.print(prefix); // prefix as qName
        html.print("</td><td></td><td></td></tr>");
    }

    @Override
    public void endPrefixMapping(String prefix) {
        html.print("<tr class=\"ContentHandler\"><td>endPrefixMapping</td><td></td><td></td><td>");
        html.print(prefix); // prefix as qName
        html.print("</td><td></td><td></td></tr>");
    }

    @Override
    public void startElement(String uri, String localName, String qName, @NotNull Attributes attributes) {
        final int length = attributes.getLength();
        html.print("<tr class=\"ContentHandler\"><td>startElement</td><td>");
        html.print(uri);
        html.print("</td><td>");
        html.print(localName);
        html.print("</td><td>");
        html.print(qName);
        html.print("</td><td></td><td>");
        html.print(length);
        html.println("</td></tr>");
        for (int index = 0; index < length; index++) {
            html.print("<tr><td>attribute</td><td>");
            html.print(attributes.getURI(index));
            html.print("</td><td>");
            html.print(attributes.getLocalName(index));
            html.print("</td><td>");
            html.print(attributes.getQName(index));
            html.print("</td><td>");
            html.print(attributes.getType(index));
            html.print("</td><td>");
            // html.print(attributes.getValue(index)); // injection
            appender.print(attributes.getValue(index), html);
            html.println("</td></tr>");
        }
    }

    @Override
    public void endElement(String uri, String localName, String qName) {
        html.print("<tr class=\"ContentHandler\"><td>endElement</td><td>");
        html.print(uri);
        html.print("</td><td>");
        html.print(localName);
        html.print("</td><td>");
        html.print(qName);
        html.print("</td><td></td><td></td></tr>");
    }

    @Override
    public void characters(@NotNull char[] array, int start, int length) {
        html.print("<tr class=\"ContentHandler\"><td>characters</td><td></td><td></td><td></td><td>C[");
        html.print(length);
        html.print("]</td><td>");
        // html.append(new String(array, start, length)); // injection
        appender.print(new ArrayRepeatCharSequence(array), start, start + length, html); // string as value
        html.println("</td></tr>");
    }

    @Override
    public void ignorableWhitespace(@NotNull char[] array, int start, int length) {
        html.print("<tr class=\"ContentHandler\"><td>ignorableWhitespace</td><td></td><td></td><td></td><td>C[");
        html.print(length);
        html.println("]</td><td></td></tr>");
    }

    @Override
    public void skippedEntity(String name) {
        html.print("<tr class=\"ContentHandler\"><td>skippedEntity</td><td></td><td></td><td>");
        html.print(name); // name as qName
        html.print("</td><td></td><td></td></tr>");
    }

    @Override
    public void startEntity(String name) {
        html.print("<tr class=\"LexicalHandler\"><td>startEntity</td><td></td><td></td><td>");
        html.print(name); // name as qName
        html.print("</td><td></td><td></td></tr>");
    }

    @Override
    public void endEntity(String name) {
        html.print("<tr class=\"LexicalHandler\"><td>endEntity</td><td></td><td></td><td>");
        html.print(name); // name as qName
        html.print("</td><td></td><td></td></tr>");
    }

    @Override
    public void comment(@NotNull char[] array, int start, int length) {
        html.print("<tr class=\"LexicalHandler\"><td>comment</td><td></td><td></td><td></td><td></td><td>");
        // html.append(new String(array, start, length)); // injection
        appender.print(new ArrayRepeatCharSequence(array), start, start + length, html); // string as value
        html.println("</td></tr>");
    }

    @Override
    public void warning(@NotNull SAXParseException e) {
        html.print("<tr class=\"ErrorHandler\"><td>warning</td><td></td><td></td><td></td><td></td><td>");
        // html.append(e.getMessage()); // injection
        appender.print(e.getMessage(), html); // message as value
        html.println("</td></tr>");
        LOGGER.warn("", e);
    }

    @Override
    public void error(@NotNull SAXParseException e) {
        html.print("<tr class=\"ErrorHandler\"><td>error</td><td></td><td></td><td></td><td></td><td>");
        // html.append(e.getMessage()); // injection
        appender.print(e.getMessage(), html); // message as value
        html.println("</td></tr>");
        LOGGER.error("", e);
    }

    @Override
    public void fatalError(@NotNull SAXParseException e) throws SAXException {
        html.print("<tr class=\"ErrorHandler\"><td>fatalError</td><td></td><td></td><td></td><td></td><td>");
        // html.append(e.getMessage()); // injection
        appender.print(e.getMessage(), html); // message as value
        html.println("</td></tr>");
        LOGGER.error("", e);
        throw e;
    }

    public static void transform(@NotNull File xmlFile, @NotNull File htmlFile) throws Exception {
        final SAXParserFactory factory = SAXParserFactory.newInstance();
        final SAXParser parser = factory.newSAXParser();
        try (PrintStream ps = new PrintStream(htmlFile, StandardCharsets.UTF_8)) { // no auto flush
            XmlToHtmlHandler2 handler = new XmlToHtmlHandler2(ps);
            handler.startHtml(xmlFile.getName());
            parser.parse(xmlFile, handler);
            handler.endHtml();
            ps.flush();
        }
    }

    public static void tryTransform(@NotNull File xmlFile, @NotNull File htmlFile) {
        try {
            transform(xmlFile, htmlFile);
        } catch (Exception e) {
            LOGGER.error("{} -> {} ({})", xmlFile, htmlFile, htmlFile.delete(), e);
        }
    }

    public static void transformAll(@NotNull Path srcRoot, @NotNull Path dstRoot) throws IOException {
        Files.walk(srcRoot).filter(XmlToHtmlHandler2::accept).forEach(
                srcPath -> {
                    try {
                        Path dstPath = dstRoot.resolve(srcRoot.relativize(srcPath));
                        if (Files.isDirectory(dstPath)) {
                            return;
                        }
                        Path dstPathParent = dstPath.getParent();
                        Files.createDirectories(dstPathParent);
                        dstPath = dstPathParent.resolve(dstPath.getFileName().toString() + ".html");
                        tryTransform(srcPath.toFile(), dstPath.toFile());
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                }
        );
    }

    private static boolean accept(Path path) {
        try {
            if (!Files.isRegularFile(path)) {
                return false;
            }
            long size = Files.size(path);
            if (40L <= size && size <= 100_000L) {
                String string = path.toString();
                int div = string.lastIndexOf('.');
                if (div != -1) {
                    string = string.substring(div + 1).toUpperCase();
                    return "XML".equals(string) || "POM".equals(string) || "SVG".equals(string);
                }
            }
        } catch (IOException ignore) {}
        return false;
    }

    public static void main(String[] args) {
        try {
            transformAll(
                    Path.of("D:\\Github\\dsl-sample\\xml"),
                    Path.of("D:\\Download\\Ultramarine\\xml2html")
            );
            transformAll(
                    Path.of("D:\\Download\\Ultramarine\\xml"),
                    Path.of("D:\\Download\\Ultramarine\\xml2html")
            );
            transformAll(
                    Path.of("D:\\Download\\MavenRepository\\org\\apache"),
                    Path.of("D:\\Download\\Ultramarine\\xml2html")
            );
        } catch (IOException e) {
            LOGGER.error("", e);
        }
    }
}
