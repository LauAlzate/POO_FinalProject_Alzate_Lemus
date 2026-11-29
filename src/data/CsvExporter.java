package data;

import domain.Report;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

public class CsvExporter {

  
    public void export(Report report, String path) throws IOException {
        File file = new File(path);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (PrintWriter writer = new PrintWriter(file, "UTF-8")) {
            writer.println(joinRow(report.getHeaders()));
            for (String[] row : report.getRows()) {
                writer.println(joinRow(row));
            }
        }
    }


    private String joinRow(String[] values) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                line.append(",");
            }
            line.append(escape(values[i]));
        }
        return line.toString();
    }

  
    private String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
