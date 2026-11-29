package domain;

import java.io.Serializable;
import java.util.ArrayList;


public class Report implements Serializable {

    private String title;
    private String[] headers;
    private ArrayList<String[]> rows;

    public Report(String title, String[] headers) {
        this.title = title;
        this.headers = headers;
        this.rows = new ArrayList<>();
    }

 
    public void addRow(String[] row) {
        if (row.length != headers.length) {
            throw new IllegalArgumentException("The row must have " + headers.length + " columns.");
        }
        rows.add(row);
    }

    public String getTitle() {
        return title;
    }

    public String[] getHeaders() {
        return headers;
    }

    public ArrayList<String[]> getRows() {
        return rows;
    }


    public boolean isEmpty() {
        return rows.isEmpty();
    }
}
