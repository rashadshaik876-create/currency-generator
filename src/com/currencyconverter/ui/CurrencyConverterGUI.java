package com.currencyconverter.ui;

import com.currencyconverter.application.ConversionResult;
import com.currencyconverter.application.CurrencyConverterService;
import com.currencyconverter.domain.ConversionException;
import com.currencyconverter.domain.Currency;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.util.List;

/**
 * Swing-based GUI (presentation layer). Talks only to the application
 * service; has no knowledge of how rates are actually stored or fetched.
 */
public class CurrencyConverterGUI extends JFrame {

    private final CurrencyConverterService converterService;

    private JTextField amountField;
    private JComboBox<Currency> fromBox;
    private JComboBox<Currency> toBox;
    private JTextArea resultArea;
    private JTextArea historyArea;
    private JLabel statusLabel;

    public CurrencyConverterGUI(CurrencyConverterService converterService) {
        super("Currency Converter");
        this.converterService = converterService;
        buildUi();
    }

    private void buildUi() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 560);
        setMinimumSize(new Dimension(640, 480));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(15, 15, 15, 15));
        setContentPane(root);

        root.add(buildInputPanel(), BorderLayout.NORTH);
        root.add(buildOutputPanel(), BorderLayout.CENTER);
        root.add(buildStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel buildInputPanel() {
        List<Currency> currencies = converterService.getSupportedCurrencies();

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Convert"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Amount
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Amount:"), gbc);
        amountField = new JTextField("100", 10);
        gbc.gridx = 1;
        panel.add(amountField, gbc);

        // From
        gbc.gridx = 2;
        panel.add(new JLabel("From:"), gbc);
        fromBox = new JComboBox<>(currencies.toArray(new Currency[0]));
        fromBox.setSelectedItem(Currency.USD);
        gbc.gridx = 3;
        panel.add(fromBox, gbc);

        // Swap button
        JButton swapButton = new JButton("\u21C4 Swap");
        gbc.gridx = 4;
        panel.add(swapButton, gbc);

        // To
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("To:"), gbc);
        toBox = new JComboBox<>(currencies.toArray(new Currency[0]));
        toBox.setSelectedItem(Currency.EUR);
        gbc.gridx = 1;
        panel.add(toBox, gbc);

        JButton convertButton = new JButton("Convert");
        gbc.gridx = 3;
        panel.add(convertButton, gbc);

        JButton clearHistoryButton = new JButton("Clear History");
        gbc.gridx = 4;
        panel.add(clearHistoryButton, gbc);

        convertButton.addActionListener(this::onConvert);
        amountField.addActionListener(this::onConvert);
        swapButton.addActionListener(e -> {
            Object f = fromBox.getSelectedItem();
            Object t = toBox.getSelectedItem();
            fromBox.setSelectedItem(t);
            toBox.setSelectedItem(f);
        });
        clearHistoryButton.addActionListener(e -> {
            converterService.clearHistory();
            historyArea.setText("");
            statusLabel.setText("History cleared.");
        });

        return panel;
    }

    private JSplitPane buildOutputPanel() {
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        JScrollPane resultScroll = new JScrollPane(resultArea);
        resultScroll.setBorder(BorderFactory.createTitledBorder("Result Details"));

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setBorder(BorderFactory.createTitledBorder("Conversion History (this session)"));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, resultScroll, historyScroll);
        split.setResizeWeight(0.55);
        return split;
    }

    private JPanel buildStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        statusLabel = new JLabel("Ready. Static offline exchange-rate table loaded.");
        panel.add(statusLabel, BorderLayout.WEST);
        return panel;
    }

    private void onConvert(ActionEvent e) {
        try {
            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            Currency from = (Currency) fromBox.getSelectedItem();
            Currency to = (Currency) toBox.getSelectedItem();

            ConversionResult result = converterService.convert(amount, from, to);

            resultArea.setText(result.detailedReport());
            refreshHistory();
            statusLabel.setText("Converted successfully.");
        } catch (NumberFormatException nfe) {
            showError("Please enter a valid numeric amount.");
        } catch (ConversionException ce) {
            showError(ce.getMessage());
        } catch (Exception ex) {
            showError("Unexpected error: " + ex.getMessage());
        }
    }

    private void refreshHistory() {
        StringBuilder sb = new StringBuilder();
        for (ConversionResult r : converterService.getHistory()) {
            sb.append(r.summaryLine()).append("\n");
        }
        historyArea.setText(sb.toString());
    }

    private void showError(String message) {
        statusLabel.setText("Error: " + message);
        JOptionPane.showMessageDialog(this, message, "Conversion Error", JOptionPane.ERROR_MESSAGE);
    }
}
