/**
 * Helper methods for money.
 *
 * All amounts are stored as whole paise in a long (Rs. 12.50 is stored as 1250).
 * I first used double, but adding doubles gave answers like 26.659999999 instead
 * of 26.66, so I switched to paise.
 *
 * @author Kshitij Taluja
 */
public class Money {

    // Rs. 1 crore, the largest amount allowed for one entry
    public static final long MAX_PAISE = 1000000000L;

    // e.g. 12.5 rupees becomes 1250 paise
    public static long toPaise(double rupees) {
        return Math.round(rupees * 100);
    }

    // Reads an amount typed by the user and returns it in paise
    public static long parse(String text, String fieldName) throws InvalidEntryException {
        text = text.trim().replace(",", "");
        if (text.isEmpty()) {
            throw new InvalidEntryException("Enter " + fieldName + ".");
        }
        // fieldName can be "Amount" or "the amount for Riya", so make the first letter a capital
        // when it starts a sentence
        String start = fieldName.substring(0, 1).toUpperCase() + fieldName.substring(1);

        // Double.parseDouble also accepts things like "1e3" and "NaN", so check the text first
        if (!isPlainNumber(text)) {

              throw new InvalidEntryException(start + " must be a number, not \"" + text + "\".");
          }
          int dot = text.indexOf('.');
          if (dot != -1 && text.length() - dot - 1 > 2) {
              throw new InvalidEntryException(start + " can have at most 2 decimal places.");
          }
          return toPaise(Double.parseDouble(text));
      }

      // True for text like "12", "12.5", ".5" or "-3". Only digits, one dot and a minus at the start.
      public static boolean isPlainNumber(String text) {
          int digits = 0;
          int dots = 0;
          for (int i = 0; i < text.length(); i++) {
              char c = text.charAt(i);
              if (c >= '0' && c <= '9') {
                  digits++;
              } else if (c == '.') {
                  dots++;
              } else if (c == '-' && i == 0) {
                  // a minus sign is fine at the start (the expense classes reject negative amounts)
              } else {
                  return false;
              }
          }
          return digits > 0 && dots <= 1;
      }

      // e.g. 123450 becomes "Rs. 1,234.50"
      public static String format(long paise) {
          String sign = "";
          if (paise < 0) {
              sign = "-";
          }
          return sign + "Rs. " + String.format("%,.2f", Math.abs(paise) / 100.0);
      }

      // For the tables, where the column header already says Rs. e.g. 123450 becomes "1,234.50"
      public static String table(long paise) {
          return String.format("%,.2f", paise / 100.0);
      }

      // For the save file, e.g. 123450 becomes "1234.50"
      public static String plain(long paise) {
          return String.format(java.util.Locale.ROOT, "%.2f", paise / 100.0);
      }
}
