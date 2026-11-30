/**
 * Categories for expenses. Used for the chart on the Summary tab.
 *
 * @author Kshitij Taluja
 */
public enum Category {
    FOOD("Food & Dining"),
    GROCERIES("Groceries"),
    RENT_BILLS("Rent & Bills"),
    TRAVEL("Travel"),
    ENTERTAINMENT("Entertainment"),
    SHOPPING("Shopping"),
    OTHER("Other");

      private final String label;

      Category(String label) {
          this.label = label;
      }

      public String getLabel() {
          return label;
      }

      // The label is shown in drop-down lists and tables.
      @Override
      public String toString() {
          return label;
      }
}
