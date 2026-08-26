package com.warpTech.collector.ui;

import com.warpTech.collector.model.FieldDefinition;
import com.warpTech.collector.model.FieldType;
import com.warpTech.collector.model.ScrapeSource;
import com.warpTech.collector.scraper.ScrapedRecord;
import com.warpTech.collector.scraper.ScraperEngine;

import java.io.IOException;
import java.util.List;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class SourceEditorDialog extends JDialog {

    private JTextField sourceNameField;
    private JTextField startUrlField;
    private JTextField recordSelectorField;

    private JTable fieldsTable;
    private DefaultTableModel fieldsTableModel;

    private JButton addFieldButton;
    private JButton removeFieldButton;
    private JButton testSourceButton;
    private JButton cancelButton;
    private JButton saveButton;

    private ScrapeSource savedSource;

    public SourceEditorDialog(JFrame parent) {
        super(parent, "Add Source", true);

        setSize(800, 550);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(parent);

        initializeComponents();
        buildInterface();
        registerListeners();
    }

    public SourceEditorDialog(JFrame parent, ScrapeSource source) {
        super(parent, "Edit Source", true);

        setSize(800, 550);
        setMinimumSize(new Dimension(700, 500));
        setLocationRelativeTo(parent);

        initializeComponents();
        buildInterface();
        registerListeners();

        loadSource(source);
    }

    private void loadSource(ScrapeSource source) {

        if (source == null) {
            return;
        }

        sourceNameField.setText(
                source.getName()
        );

        startUrlField.setText(
                source.getStartUrl()
        );

        recordSelectorField.setText(
                source.getRecordSelector()
        );

        fieldsTableModel.setRowCount(0);

        for (FieldDefinition field : source.getFields()) {

            fieldsTableModel.addRow(
                    new Object[]{
                            field.getName(),
                            field.getSelector(),
                            field.getType(),
                            field.isRequired()
                    }
            );
        }
    }

    private void initializeComponents() {

        sourceNameField = new JTextField(30);
        startUrlField = new JTextField(30);
        recordSelectorField = new JTextField(30);

        sourceNameField.setToolTipText(
                "Enter a name for this source, for example Quotes Test"
        );

        startUrlField.setToolTipText(
                "Enter the full URL, for example: https://quotes.toscrape.com/"
        );

        recordSelectorField.setToolTipText(
                "Enter the CSS selector for each record, for example: .quote"
        );

        addFocusHighlight(sourceNameField);
        addFocusHighlight(startUrlField);
        addFocusHighlight(recordSelectorField);

        String[] columns = {
                "Field Name",
                "CSS Selector",
                "Type",
                "Required"
        };

        fieldsTableModel = new DefaultTableModel(columns, 0) {

            @Override
            public Class<?> getColumnClass(int columnIndex) {

                if (columnIndex == 2) {
                    return FieldType.class;
                }

                if (columnIndex == 3) {
                    return Boolean.class;
                }

                return String.class;
            }
        };

        fieldsTable = new JTable(fieldsTableModel);

        // Show example hints in empty Field Name and CSS Selector cells
        DefaultTableCellRenderer hintRenderer =
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                            JTable table,
                            Object value,
                            boolean isSelected,
                            boolean hasFocus,
                            int row,
                            int column
                    ) {

                        super.getTableCellRendererComponent(
                                table,
                                value,
                                isSelected,
                                hasFocus,
                                row,
                                column
                        );

                        if (
                                value == null
                                        || value.toString().isBlank()
                        ) {

                            if (column == 0) {
                                setText("e.g. Author");

                            } else if (column == 1) {
                                setText("e.g. .author");
                            }

                            if (!isSelected) {
                                setForeground(Color.GRAY);
                            }

                        } else {

                            setText(
                                    value.toString()
                            );

                            if (!isSelected) {
                                setForeground(
                                        table.getForeground()
                                );
                            }
                        }

                        return this;
                    }
                };

        fieldsTable.getColumnModel()
                .getColumn(0)
                .setCellRenderer(
                        hintRenderer
                );

        fieldsTable.getColumnModel()
                .getColumn(1)
                .setCellRenderer(
                        hintRenderer
                );

        fieldsTable.setRowHeight(28);
        fieldsTable.setFillsViewportHeight(true);

        fieldsTable.setToolTipText(
                "Click a cell to edit it. " +
                        "Field Name is the output column name. " +
                        "CSS Selector identifies the page element to collect. " +
                        "Type controls how the scraped value is interpreted."
        );

        JComboBox<FieldType> typeComboBox =
                new JComboBox<>(
                        FieldType.values()
                );

        fieldsTable.getColumnModel()
                .getColumn(2)
                .setCellEditor(
                        new DefaultCellEditor(
                                typeComboBox
                        )
                );

        addFieldButton =
                new JButton(
                        "+ Add Field"
                );

        removeFieldButton =
                new JButton(
                        "Remove Field"
                );

        addFieldButton.setToolTipText(
                "Add another piece of information to collect from each record."
        );

        removeFieldButton.setToolTipText(
                "Remove the selected field."
        );

        testSourceButton =
                new JButton(
                        "Test Source"
                );

        cancelButton =
                new JButton(
                        "Cancel"
                );

        saveButton =
                new JButton(
                        "Save Source"
                );
    }

    private void buildInterface() {

        JPanel mainPanel =
                new JPanel(
                        new BorderLayout(
                                10,
                                10
                        )
                );

        mainPanel.setBorder(
                new EmptyBorder(
                        15,
                        15,
                        15,
                        15
                )
        );

        JPanel sourceDetailsPanel =
                new JPanel(
                        new GridBagLayout()
                );

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.insets =
                new Insets(
                        5,
                        5,
                        5,
                        5
                );

        gbc.anchor =
                GridBagConstraints.WEST;

        gbc.fill =
                GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;

        sourceDetailsPanel.add(
                new JLabel(
                        "Source Name:"
                ),
                gbc
        );

        gbc.gridx = 1;
        gbc.weightx = 1;

        sourceDetailsPanel.add(
                sourceNameField,
                gbc
        );

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;

        sourceDetailsPanel.add(
                new JLabel(
                        "Starting URL:"
                ),
                gbc
        );

        gbc.gridx = 1;
        gbc.weightx = 1;

        sourceDetailsPanel.add(
                startUrlField,
                gbc
        );

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0;

        sourceDetailsPanel.add(
                new JLabel(
                        "Record Selector:"
                ),
                gbc
        );

        gbc.gridx = 1;
        gbc.weightx = 1;

        sourceDetailsPanel.add(
                recordSelectorField,
                gbc
        );

        JPanel fieldsPanel =
                new JPanel(
                        new BorderLayout(
                                5,
                                5
                        )
                );

        fieldsPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Fields to Collect"
                )
        );

        JScrollPane scrollPane =
                new JScrollPane(
                        fieldsTable
                );

        JPanel fieldButtonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT
                        )
                );

        fieldButtonPanel.add(
                addFieldButton
        );

        fieldButtonPanel.add(
                removeFieldButton
        );

        fieldsPanel.add(
                scrollPane,
                BorderLayout.CENTER
        );

        fieldsPanel.add(
                fieldButtonPanel,
                BorderLayout.SOUTH
        );

        JPanel bottomPanel =
                new JPanel(
                        new BorderLayout()
                );

        JPanel leftButtons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.LEFT
                        )
                );

        leftButtons.add(
                testSourceButton
        );

        JPanel rightButtons =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.RIGHT
                        )
                );

        rightButtons.add(
                cancelButton
        );

        rightButtons.add(
                saveButton
        );

        bottomPanel.add(
                leftButtons,
                BorderLayout.WEST
        );

        bottomPanel.add(
                rightButtons,
                BorderLayout.EAST
        );

        mainPanel.add(
                sourceDetailsPanel,
                BorderLayout.NORTH
        );

        mainPanel.add(
                fieldsPanel,
                BorderLayout.CENTER
        );

        mainPanel.add(
                bottomPanel,
                BorderLayout.SOUTH
        );

        setContentPane(
                mainPanel
        );
    }

    private void registerListeners() {

        addFieldButton.addActionListener(
                e -> addFieldRow()
        );

        removeFieldButton.addActionListener(
                e -> removeSelectedField()
        );

        cancelButton.addActionListener(
                e -> dispose()
        );

        saveButton.addActionListener(
                e -> saveSource()
        );

        testSourceButton.addActionListener(
                e -> testSource()
        );
    }

    private void addFieldRow() {

        fieldsTableModel.addRow(
                new Object[]{
                        "",
                        "",
                        FieldType.TEXT,
                        false
                }
        );
    }

    private void removeSelectedField() {

        int selectedRow =
                fieldsTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select a field to remove.",
                    "No Field Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        fieldsTableModel.removeRow(
                selectedRow
        );
    }

    private void saveSource() {

        if (fieldsTable.isEditing()) {
            fieldsTable.getCellEditor()
                    .stopCellEditing();
        }

        String sourceName =
                sourceNameField
                        .getText()
                        .trim();

        String startUrl =
                startUrlField
                        .getText()
                        .trim();

        String recordSelector =
                recordSelectorField
                        .getText()
                        .trim();

        if (sourceName.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Source name is required.",
                    "Missing Source Name",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (startUrl.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Starting URL is required.",
                    "Missing URL",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        ScrapeSource source =
                new ScrapeSource(
                        sourceName,
                        startUrl,
                        recordSelector
                );

        for (
                int row = 0;
                row < fieldsTableModel.getRowCount();
                row++
        ) {

            String fieldName =
                    getStringValue(
                            row,
                            0
                    );

            String selector =
                    getStringValue(
                            row,
                            1
                    );

            FieldType type =
                    getFieldType(
                            row
                    );

            boolean required =
                    Boolean.TRUE.equals(
                            fieldsTableModel.getValueAt(
                                    row,
                                    3
                            )
                    );

            if (fieldName.isEmpty()) {
                continue;
            }

            FieldDefinition field =
                    new FieldDefinition(
                            fieldName,
                            selector,
                            type,
                            required
                    );

            source.addField(
                    field
            );
        }

        savedSource =
                source;

        dispose();
    }

    private String getStringValue(
            int row,
            int column
    ) {

        Object value =
                fieldsTableModel.getValueAt(
                        row,
                        column
                );

        if (value == null) {
            return "";
        }

        return value
                .toString()
                .trim();
    }

    private FieldType getFieldType(
            int row
    ) {

        Object value =
                fieldsTableModel.getValueAt(
                        row,
                        2
                );

        if (value instanceof FieldType) {
            return (FieldType) value;
        }

        if (value != null) {

            String valueText =
                    value.toString()
                            .trim();

            for (
                    FieldType fieldType :
                    FieldType.values()
            ) {

                if (
                        fieldType.toString()
                                .equalsIgnoreCase(
                                        valueText
                                )
                ) {

                    return fieldType;
                }

                if (
                        fieldType.name()
                                .equalsIgnoreCase(
                                        valueText
                                )
                ) {

                    return fieldType;
                }
            }
        }

        return FieldType.TEXT;
    }

    private void testSource() {

        if (fieldsTable.isEditing()) {
            fieldsTable.getCellEditor()
                    .stopCellEditing();
        }

        String sourceName =
                sourceNameField
                        .getText()
                        .trim();

        String startUrl =
                startUrlField
                        .getText()
                        .trim();

        String recordSelector =
                recordSelectorField
                        .getText()
                        .trim();

        if (startUrl.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Starting URL is required before testing.",
                    "Missing URL",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (recordSelector.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Record Selector is required before testing.",
                    "Missing Record Selector",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        ScrapeSource testSource =
                new ScrapeSource(
                        sourceName,
                        startUrl,
                        recordSelector
                );

        for (
                int row = 0;
                row < fieldsTableModel.getRowCount();
                row++
        ) {

            String fieldName =
                    getStringValue(
                            row,
                            0
                    );

            String selector =
                    getStringValue(
                            row,
                            1
                    );

            FieldType type =
                    getFieldType(
                            row
                    );

            boolean required =
                    Boolean.TRUE.equals(
                            fieldsTableModel.getValueAt(
                                    row,
                                    3
                            )
                    );

            if (
                    fieldName.isEmpty()
                            || selector.isEmpty()
            ) {

                continue;
            }

            FieldDefinition field =
                    new FieldDefinition(
                            fieldName,
                            selector,
                            type,
                            required
                    );

            testSource.addField(
                    field
            );
        }

        if (
                testSource
                        .getFields()
                        .isEmpty()
        ) {

            JOptionPane.showMessageDialog(
                    this,
                    "Add at least one field with a CSS selector before testing.",
                    "No Fields",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        ScraperEngine scraperEngine =
                new ScraperEngine();

        try {

            List<ScrapedRecord> records =
                    scraperEngine.scrape(
                            testSource
                    );

            if (records.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "The connection succeeded, but no records were found.\n\n" +
                                "Check the Record Selector:\n" +
                                recordSelector,
                        "Test Source",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            StringBuilder message =
                    new StringBuilder();

            message.append(
                    "Test successful!\n\n"
            );

            message.append(
                    "Records found: "
            );

            message.append(
                    records.size()
            );

            message.append(
                    "\n\nFirst record:\n"
            );

            ScrapedRecord firstRecord =
                    records.get(0);

            for (
                    var entry :
                    firstRecord
                            .getFields()
                            .entrySet()
            ) {

                message.append(
                        entry.getKey()
                );

                message.append(
                        ": "
                );

                message.append(
                        entry.getValue()
                );

                message.append(
                        "\n"
                );
            }

            JTextArea textArea =
                    new JTextArea(
                            message.toString()
                    );

            textArea.setEditable(
                    false
            );

            textArea.setLineWrap(
                    true
            );

            textArea.setWrapStyleWord(
                    true
            );

            JScrollPane scrollPane =
                    new JScrollPane(
                            textArea
                    );

            scrollPane.setPreferredSize(
                    new Dimension(
                            500,
                            300
                    )
            );

            JOptionPane.showMessageDialog(
                    this,
                    scrollPane,
                    "Test Source",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to connect to the website.\n\n" +
                            ex.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "The source could not be tested.\n\n" +
                            ex.getMessage(),
                    "Test Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public ScrapeSource getSavedSource() {
        return savedSource;
    }

    private void addFocusHighlight(
            JTextField textField
    ) {

        var normalBorder =
                BorderFactory.createLineBorder(
                        Color.GRAY,
                        1
                );

        var focusedBorder =
                BorderFactory.createLineBorder(
                        new Color(
                                70,
                                130,
                                180
                        ),
                        2
                );

        textField.setBorder(
                normalBorder
        );

        textField.addFocusListener(
                new java.awt.event.FocusAdapter() {

                    @Override
                    public void focusGained(
                            java.awt.event.FocusEvent e
                    ) {

                        textField.setBorder(
                                focusedBorder
                        );
                    }

                    @Override
                    public void focusLost(
                            java.awt.event.FocusEvent e
                    ) {

                        textField.setBorder(
                                normalBorder
                        );
                    }
                }
        );
    }
}