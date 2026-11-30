# SplitMate · CS70 Java OOP project

An offline Swing expense tracker for groups. Split a bill equally, by exact amount, or by percentage. Follow each member's running balance, then record the suggested repayments to settle the group.

## Run the desktop app

Download and extract this repository. Open its folder in IntelliJ IDEA, select JDK 21, and mark `src` as Sources Root if IntelliJ prompts you. Run **Demo.java** for the Jaipur weekend or **Main.java** for your own saved group. Demo starts fresh on each launch.

From a terminal in the project folder with JDK 21 on PATH:

```sh
mkdir out
javac -encoding UTF-8 -d out src/*.java
java -cp out Demo
```

Run `java -cp out Main` for a persistent group. Keep the same working directory between launches so the app finds your existing save file.

## A 90-second walkthrough

1. Launch Demo. The Summary opens on a three-person trip. The guesthouse, cab and dinner total Rs. 7,200. The two charts show where the money went and who is owed money.
2. Open Statements and select Kshitij. The guesthouse advances his balance by Rs. 3,600. His dinner share reduces it by Rs. 300. Dev's Rs. 500 repayment leaves Rs. 2,800 due back.
3. Open Expenses to show the equal, exact and percentage splits behind those figures.
4. Open Settle Up. Record the two suggested payments. Return to Summary and Statements. The balances clear while spending stays at Rs. 7,200.

## OOP in the demo

`EqualExpense`, `ExactExpense` and `PercentExpense` implement their own share calculations. Both the group balance and the personal statement call `Transaction.getShares()`, so the same calculation drives both views. A `Payment` uses the same interface to move a balance between two people. `Group` owns the ledger, and `FileManager` saves and restores it.

## Verify

After compiling, run `java -cp out SplitMateTest` and `java -cp out DemoTest`. The latter saves and reloads the sample trip, reconciles each statement with the group ledger, and records the complete settlement plan.

Kshitij Taluja · CS70 Assignment 2
