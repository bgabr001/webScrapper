package com.warpTech.collector.ui;

import com.warpTech.collector.model.ScrapeSource;
import com.warpTech.collector.source.SourceManager;
import com.warpTech.collector.model.FieldDefinition;
import com.warpTech.collector.scraper.ScrapedRecord;
import com.warpTech.collector.scraper.ScraperEngine;
import com.warpTech.collector.exports.CsvExporter;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.CancellationException;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

public class MainWindow extends JFrame {

    private final SourceManager sourceManager = new SourceManager();
    private final ScraperEngine scraperEngine = new ScraperEngine();

    private SwingWorker<List<ScrapedRecord>, Void> scrapeWorker;

    private JComboBox<String> sourceComboBox;

    private JButton runButton;
    private JButton stopButton;
    private JButton addSourceButton;
    private JButton editSourceButton;
    private JButton deleteSourceButton;

    private JProgressBar progressBar;

    private JLabel successfulLabel;
    private JLabel failedLabel;
    private JLabel remainingLabel;

    private JTable resultsTable;
    private DefaultTableModel tableModel;

    private JButton excelButton;
    private JButton csvButton;
    private JButton jsonButton;
    private JButton saveProjectButton;

    public MainWindow() {
        setTitle("WarpTech Data Collector");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);

        initializeComponents();
        buildInterface();
    }

    private void initializeComponents() {

        sourceComboBox = new JComboBox<>();

        for (ScrapeSource source : sourceManager.getSources()) {
            sourceComboBox.addItem(source.getName());
        }

        runButton = new JButton("Run");
        stopButton = new JButton("Stop");
        addSourceButton = new JButton("Add Source");
        editSourceButton = new JButton("Edit Source");
        deleteSourceButton = new JButton("Delete Source");

        stopButton.setEnabled(false);

        runButton.addActionListener(
                e -> runSelectedSource());

        stopButton.addActionListener(
                e -> stopScraping());

        addSourceButton.addActionListener(
                e -> openAddSourceDialog());

        editSourceButton.addActionListener(
                e -> openEditSourceDialog());

        deleteSourceButton.addActionListener(
                e -> deleteSelectedSource());

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setString("Ready");

        successfulLabel = new JLabel("Successful: 0");
        failedLabel = new JLabel("Failed: 0");
        remainingLabel = new JLabel("Remaining: 0");

        String[] columns = {};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        resultsTable = new JTable(tableModel);
        resultsTable.setRowHeight(28);
        resultsTable.setFillsViewportHeight(true);



        excelButton = new JButton("Excel");
        csvButton = new JButton("CSV");
        jsonButton = new JButton("JSON");
        saveProjectButton = new JButton("Save Project");

        csvButton.addActionListener(
                e -> exportCsv()
        );
    }

    private void buildInterface() {

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel();
        topPanel.setLayout(
                new BoxLayout(topPanel, BoxLayout.Y_AXIS)
        );

        JPanel sourcePanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        JLabel sourceLabel = new JLabel("Source:");

        sourcePanel.add(sourceLabel);
        sourcePanel.add(sourceComboBox);

        JPanel controlPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        controlPanel.add(runButton);
        controlPanel.add(stopButton);
        controlPanel.add(addSourceButton);
        controlPanel.add(editSourceButton);
        controlPanel.add(deleteSourceButton);

        topPanel.add(sourcePanel);
        topPanel.add(controlPanel);

        JPanel progressSection = new JPanel();
        progressSection.setLayout(
                new BoxLayout(
                        progressSection,
                        BoxLayout.Y_AXIS
                )
        );

        progressSection.setBorder(
                BorderFactory.createTitledBorder("Progress")
        );

        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        progressBar.setMaximumSize(
                new Dimension(
                        Integer.MAX_VALUE,
                        30
                )
        );

        JPanel statisticsPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.LEFT,
                        30,
                        5
                )
        );

        statisticsPanel.add(successfulLabel);
        statisticsPanel.add(failedLabel);
        statisticsPanel.add(remainingLabel);

        progressSection.add(progressBar);
        progressSection.add(statisticsPanel);

        topPanel.add(progressSection);

        JScrollPane scrollPane =
                new JScrollPane(resultsTable);

        JPanel exportPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        exportPanel.add(excelButton);
        exportPanel.add(csvButton);
        exportPanel.add(jsonButton);
        exportPanel.add(saveProjectButton);

        mainPanel.add(
                topPanel,
                BorderLayout.NORTH
        );

        mainPanel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        mainPanel.add(
                exportPanel,
                BorderLayout.SOUTH
        );

        setContentPane(mainPanel);
    }

    private void openAddSourceDialog() {

        SourceEditorDialog dialog =
                new SourceEditorDialog(this);

        dialog.setVisible(true);

        ScrapeSource source =
                dialog.getSavedSource();

        if (source != null) {

            sourceManager.addSource(source);

            sourceComboBox.addItem(
                    source.getName()
            );

            sourceComboBox.setSelectedItem(
                    source.getName()
            );
        }
    }

    private void deleteSelectedSource() {

        String selectedSourceName =
                (String) sourceComboBox.getSelectedItem();

        if (selectedSourceName == null
                || selectedSourceName.isBlank()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a source to delete.",
                    "No Source Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        ScrapeSource selectedSource =
                sourceManager.findSourceByName(selectedSourceName);

        if (selectedSource == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "The selected source could not be found.",
                    "Source Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete \"" +
                        selectedSourceName + "\"?",
                "Delete Source",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        sourceManager.removeSource(selectedSource);
        sourceComboBox.removeItem(selectedSourceName);

        tableModel.setRowCount(0);
        tableModel.setColumnCount(0);
        tableModel.setColumnIdentifiers(
                new Object[]{"Results"}
        );

        progressBar.setValue(0);
        progressBar.setString("Ready");

        successfulLabel.setText("Successful: 0");
        failedLabel.setText("Failed: 0");
        remainingLabel.setText("Remaining: 0");
    }

    private void openEditSourceDialog() {

        String selectedSourceName =
                (String) sourceComboBox.getSelectedItem();

        if (selectedSourceName == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a source to edit.",
                    "No Source Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        ScrapeSource oldSource =
                sourceManager.findSourceByName(
                        selectedSourceName
                );

        if (oldSource == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "The selected source could not be found.",
                    "Source Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        SourceEditorDialog dialog =
                new SourceEditorDialog(
                        this,
                        oldSource
                );

        dialog.setVisible(true);

        ScrapeSource editedSource =
                dialog.getSavedSource();

        if (editedSource != null) {

            sourceManager.updateSource(
                    oldSource,
                    editedSource
            );

            sourceComboBox.removeItem(
                    selectedSourceName
            );

            sourceComboBox.addItem(
                    editedSource.getName()
            );

            sourceComboBox.setSelectedItem(
                    editedSource.getName()
            );
        }
    }

    private void stopScraping() {
        if (scrapeWorker == null || scrapeWorker.isDone()){
            return;
        }
        scrapeWorker.cancel(true);

        progressBar.setIndeterminate(false);
        progressBar.setValue(0);
        progressBar.setString("Stopped.....");

        stopButton.setEnabled(false);
    }

    private void runSelectedSource() {

        String selectedSourceName =
                (String) sourceComboBox.getSelectedItem();

        if (selectedSourceName == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a source first.",
                    "No Source Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        ScrapeSource source =
                sourceManager.findSourceByName(
                        selectedSourceName
                );

        if (source == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "The selected source could not be found.",
                    "Source Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Build the result table columns.
        String[] columns =
                new String[source.getFields().size()];

        for (int i = 0;
             i < source.getFields().size();
             i++) {

            FieldDefinition field =
                    source.getFields().get(i);

            columns[i] = field.getName();
        }

        tableModel.setColumnIdentifiers(columns);
        tableModel.setRowCount(0);

        // Reset progress information.
        progressBar.setMinimum(0);
        progressBar.setMaximum(100);
        progressBar.setValue(0);
        progressBar.setIndeterminate(true);
        progressBar.setString("Scraping...");

        successfulLabel.setText("Successful: 0");
        failedLabel.setText("Failed: 0");
        remainingLabel.setText("Remaining: --");

        // Prevent another scrape from being started.
        runButton.setEnabled(false);
        stopButton.setEnabled(true);

        scrapeWorker = new SwingWorker<List<ScrapedRecord>, Void>() {

                    @Override
                    protected List<ScrapedRecord> doInBackground() throws Exception {

                        // THIS runs on a background thread.
                        return scraperEngine.scrape(source, this::isCancelled
                        );
                    }

                    @Override
                    protected void done() {

                        try {

                            List<ScrapedRecord> records = get();

                            int totalRecords = records.size();

                            progressBar.setIndeterminate(false);
                            progressBar.setMaximum(
                                    Math.max(totalRecords, 1)
                            );

                            int successful = 0;
                            int failed = 0;
                            int processed = 0;

                            remainingLabel.setText("Remaining: " + totalRecords);

                            for (ScrapedRecord record : records) {

                                Object[] row =
                                        new Object[
                                                source.getFields().size()
                                                ];

                                for (int i = 0;
                                     i < source.getFields().size();
                                     i++) {

                                    FieldDefinition field =
                                            source.getFields().get(i);

                                    row[i] =
                                            record.getField(
                                                    field.getName()
                                            );
                                }

                                tableModel.addRow(row);

                                // Count the record as successful or failed
// based on required-field validation.
                                if (record.isValid()) {
                                    successful++;
                                } else {
                                    failed++;

                                    System.out.println(
                                            "Record failed validation: "
                                                    + record.getValidationError()
                                    );
                                }

                                processed++;

                                progressBar.setValue(processed);

                                progressBar.setString(
                                        processed +
                                                " / " +
                                                totalRecords
                                );

                                successfulLabel.setText(
                                        "Successful: " +
                                                successful
                                );

                                failedLabel.setText(
                                        "Failed: " +
                                                failed
                                );

                                remainingLabel.setText(
                                        "Remaining: " +
                                                (totalRecords - processed)
                                );
                            }

                            if (totalRecords == 0) {
                                progressBar.setValue(0);
                                progressBar.setString(
                                        "No records found"
                                );
                            }

                        } catch (CancellationException ex) {

                            progressBar.setIndeterminate(false);
                            progressBar.setValue(0);
                            progressBar.setString("Stopped");

                            remainingLabel.setText("Remaining: --");

                        } catch (Exception ex) {

                            progressBar.setIndeterminate(false);
                            progressBar.setValue(0);
                            progressBar.setString("Failed");

                            failedLabel.setText("Failed: 1");

                            JOptionPane.showMessageDialog(
                                    MainWindow.this,
                                    "Scraping failed:\n" +
                                            ex.getMessage(),
                                    "Scraping Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                        } finally {

                            runButton.setEnabled(true);
                            stopButton.setEnabled(false);
                            scrapeWorker = null;
                        }
                    }
                };

        scrapeWorker.execute();
    }

    private void exportCsv() {

        // Make sure there is data to export.
        if (tableModel.getRowCount() == 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "There are no scraped records to export.\n"
                            + "Run a source first.",
                    "Nothing to Export",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        JFileChooser fileChooser =
                new JFileChooser();

        fileChooser.setDialogTitle(
                "Export CSV"
        );

        fileChooser.setFileFilter(
                new FileNameExtensionFilter(
                        "CSV Files (*.csv)",
                        "csv"
                )
        );

        String sourceName =
                (String) sourceComboBox.getSelectedItem();

        if (sourceName == null
                || sourceName.isBlank()) {

            sourceName = "scraped-data";
        }

        String safeSourceName =
                sourceName.replaceAll(
                        "[^a-zA-Z0-9-_]",
                        "_"
                );

        fileChooser.setSelectedFile(
                new File(
                        safeSourceName + ".csv"
                )
        );

        int result =
                fileChooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile =
                fileChooser.getSelectedFile();

        // Automatically add .csv if needed.
        if (!selectedFile
                .getName()
                .toLowerCase()
                .endsWith(".csv")) {

            selectedFile =
                    new File(
                            selectedFile
                                    .getAbsolutePath()
                                    + ".csv"
                    );
        }

        // Ask before replacing an existing file.
        if (selectedFile.exists()) {

            int overwrite =
                    JOptionPane.showConfirmDialog(
                            this,
                            "The file already exists:\n\n"
                                    + selectedFile.getName()
                                    + "\n\nReplace it?",
                            "Replace File?",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );

            if (overwrite
                    != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {

            CsvExporter.exportTable(
                    tableModel,
                    selectedFile
            );

            JOptionPane.showMessageDialog(
                    this,
                    "CSV export completed successfully.\n\n"
                            + selectedFile.getAbsolutePath(),
                    "Export Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "CSV export failed:\n"
                            + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}