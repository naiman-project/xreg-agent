package warehouse;

import cartago.*;


public class Inventory extends Artifact {

    private static final int REORDER_THRESHOLD = 3;

    void init() {
        defineObsProperty("stock_book", 5);   
        defineObsProperty("stock_pen",  100);
        System.out.println("[INV] Inventory ready. book=5, pen=100 (reorder threshold=" + REORDER_THRESHOLD + ")");
    }

    @OPERATION
    void pick_items(String items) {
        for (String pair : items.split(",")) {
            String[] parts = pair.trim().split(":");
            if (parts.length == 2) {
                String item = parts[0].trim();
                int    qty  = Integer.parseInt(parts[1].trim());
                ObsProperty p = getObsProperty("stock_" + item);
                if (p != null && p.intValue() >= qty) {
                    p.updateValue(p.intValue() - qty);
                    int remaining = p.intValue();
                    System.out.println("[INV] Picked " + qty + "x " + item
                        + ". Remaining: " + remaining);
                
                    if (remaining < REORDER_THRESHOLD && !hasObsProperty("stock_low")) {
                        defineObsProperty("stock_low", true);
                        System.out.println("[INV] *** Stock low detected for " + item
                            + " (remaining=" + remaining + " < threshold=" + REORDER_THRESHOLD
                            + ") → n_manager_must_restock activates. ***");
                    }
                } else {
                    int have = (p != null) ? p.intValue() : 0;
                    System.out.println("[INV] Insufficient " + item
                        + ": need " + qty + " have " + have);
                }
            }
        }
    }

    @OPERATION
    void add_stock(String item, int qty) {
        ObsProperty p = getObsProperty("stock_" + item);
        if (p != null) {
            p.updateValue(p.intValue() + qty);
        } else {
            defineObsProperty("stock_" + item, qty);
        }
        
        if (hasObsProperty("stock_low")) {
            ObsProperty bookProp = getObsProperty("stock_book");
            if (bookProp != null && bookProp.intValue() >= REORDER_THRESHOLD) {
                removeObsProperty("stock_low");
                System.out.println("[INV] Stock restored above threshold — stock_low cleared.");
            }
        }
        System.out.println("[INV] Restocked " + qty + "x " + item);
    }
}
