package com.example.inventory;

import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class ReportService {

    private static final String REPORT_DIR = "/var/inventory/reports/";

    public String readReport(String file) {
        try {
            // Path traversal: file name is not validated
            return new String(Files.readAllBytes(Paths.get(REPORT_DIR + file)), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "Report not found";
        }
    }

    public String export(String format) {
        try {
            // OS command injection
            Process p = Runtime.getRuntime().exec(new String[]{"sh", "-c", "inventory-export --format " + format});
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder out = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) {
                    out.append(line).append('\n');
                }
                return out.toString();
            }
        } catch (Exception e) {
            return "Export failed";
        }
    }

    public String importXml(InputStream body) {
        try {
            // XXE: external entities are not disabled
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(body);
            return "Imported " + doc.getDocumentElement().getChildNodes().getLength() + " nodes";
        } catch (Exception e) {
            return "Import failed";
        }
    }

    public String restore(InputStream body) {
        try (ObjectInputStream in = new ObjectInputStream(body)) {
            // Insecure deserialization of untrusted data
            Object snapshot = in.readObject();
            return "Restored " + snapshot.getClass().getName();
        } catch (Exception e) {
            return "Restore failed";
        }
    }
}
