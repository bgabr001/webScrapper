package com.warpTech.collector.exports;

import javax.swing.table.TableModel;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class CsvExporter {

    public static void exportTable(TableModel tableModel, File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            //write column header
            for (int column = 0; column < tableModel.getColumnCount(); column++) {
                writer.write(escapeCsv(tableModel.getColumnName(column)));

                if (column < tableModel.getColumnCount() - 1) {
                    writer.write(",");
                }
            }
            writer.newLine();

            // Write rows.
            for (int row = 0;
                 row < tableModel.getRowCount();
                 row++) {

                for (int column = 0;
                     column < tableModel.getColumnCount();
                     column++) {

                    Object value =
                            tableModel.getValueAt(
                                    row,
                                    column
                            );

                    String text =
                            value == null
                                    ? ""
                                    : value.toString();

                    writer.write(
                            escapeCsv(text)
                    );

                    if (column
                            < tableModel.getColumnCount() - 1) {
                        writer.write(",");
                    }
                }

                writer.newLine();
            }
        }
    }

    private static String escapeCsv(String value) {

        if (value == null) {
            return "";
        }

        boolean needsQuotes =
                value.contains(",")
                        || value.contains("\"")
                        || value.contains("\n")
                        || value.contains("\r");

        String escaped =
                value.replace(
                        "\"",
                        "\"\""
                );

        if (needsQuotes) {
            return "\"" + escaped + "\"";
        }

        return escaped;
    }
}
