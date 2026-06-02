package warehouse;

import cartago.*;

/**
 * Inventory — tracks stock levels for warehouse items.
 * Focused by manager, picker, and packer.
 */
public class Inventory extends Artifact {

    void init() {
        defineObsProperty("stock_book",  50);
        defineObsProperty("stock_pen",   100);
        System.out.println("[INV] Inventory ready. book=50, pen=100");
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
                    System.out.println("[INV] Picked " + qty + "x " + item + ". Remaining: " + p.intValue());
                } else {
                    int have = (p != null) ? p.intValue() : 0;
                    System.out.println("[INV] Insufficient " + item + ": need " + qty + " have " + have);
                    signal("stock_insufficient", item);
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
        System.out.println("[INV] Restocked " + qty + "x " + item);
    }
}
