# Currency Converter (Java, Domain-Driven, Swing GUI)

A small but properly layered Java desktop app that converts amounts between
12 currencies, with a Swing GUI, a detailed result breakdown, and a running
session history.

## Project structure (domain-driven layering)

```
CurrencyConverterApp/
├── src/com/currencyconverter/
│   ├── domain/
│   │   ├── Currency.java              Enum: supported currencies (code, name, symbol)
│   │   ├── Money.java                 Value object: amount + currency
│   │   ├── ExchangeRate.java          Value object: rate between two currencies
│   │   ├── ConversionException.java   Domain-specific error
│   │   └── repository/
│   │       └── ExchangeRateRepository.java   Port (interface) for rate lookups
│   ├── infrastructure/
│   │   └── InMemoryExchangeRateRepository.java  Adapter: static offline rate table
│   ├── application/
│   │   ├── CurrencyConverterService.java  Use-case orchestration + history
│   │   └── ConversionResult.java          Rich result (summary + detailed report)
│   ├── ui/
│   │   └── CurrencyConverterGUI.java      Swing GUI (presentation layer)
│   └── Main.java                          Composition root / entry point
├── .vscode/
│   ├── launch.json                        Run/debug config for VS Code
│   └── settings.json                      Source/output folder config
└── README.md
```

This follows a simple **domain-driven design** split:
- **domain** — pure business rules and models, no dependency on Swing or any I/O.
- **infrastructure** — concrete implementations (here, a static in-memory rate table;
  swappable for a live web API without touching the domain or UI).
- **application** — use cases that coordinate domain objects and the repository port.
- **ui** — Swing GUI, depends only on the application layer.

## Features / output content

- Convert between 12 currencies (USD, EUR, GBP, JPY, INR, AUD, CAD, CHF, CNY, NZD, SGD, ZAR)
- Detailed result panel: original amount, converted amount, exchange rate used,
  timestamp the rate was recorded, and the inverse rate
- Running conversion history for the session (timestamped log)
- Swap button to flip "From"/"To" instantly
- Input validation with clear error dialogs (non-numeric or non-positive amounts,
  unsupported currency pairs)
- Native OS look-and-feel applied automatically

## How to run in VS Code

1. Open the `CurrencyConverterApp` folder in VS Code.
2. Install the **Extension Pack for Java** (Microsoft) if you don't already have it —
   VS Code will usually prompt you automatically when it detects `.java` files.
3. Open `src/com/currencyconverter/Main.java` and click **Run** above the `main` method,
   or press **F5** (uses the provided `.vscode/launch.json`).
4. The GUI window will open. Enter an amount, pick "From"/"To" currencies, and click
   **Convert**.

## How to run from a terminal (no VS Code needed)

From the project root:

```bash
# Compile
find src -name "*.java" > sources.txt
javac -d bin @sources.txt

# Run
java -cp bin com.currencyconverter.Main
```

(Requires a JDK, version 11 or later, on your PATH.)

## Notes on exchange rates

Rates are stored as a static, offline table in `InMemoryExchangeRateRepository`
(quoted against USD) so the project runs with zero external dependencies or
network access. To use live rates instead:

1. Create a new class implementing `ExchangeRateRepository` in `infrastructure/`
   that calls a live rate API (e.g. via `java.net.http.HttpClient`).
2. In `Main.java`, swap `new InMemoryExchangeRateRepository()` for your new class.

No other layer needs to change — that's the benefit of the repository port.
