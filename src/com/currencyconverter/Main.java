package com.currencyconverter;

import com.currencyconverter.application.CurrencyConverterService;
import com.currencyconverter.domain.repository.ExchangeRateRepository;
import com.currencyconverter.infrastructure.InMemoryExchangeRateRepository;
import com.currencyconverter.ui.CurrencyConverterGUI;

import javax.swing.*;

/**
 * Composition root: wires infrastructure -> application -> presentation.
 */
public class Main {
    public static void main(String[] args) {
        // Use the system's native look and feel for a more polished GUI
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to default look and feel
        }

        ExchangeRateRepository rateRepository = new InMemoryExchangeRateRepository();
        CurrencyConverterService converterService = new CurrencyConverterService(rateRepository);

        SwingUtilities.invokeLater(() -> {
            CurrencyConverterGUI gui = new CurrencyConverterGUI(converterService);
            gui.setVisible(true);
        });
    }
}
