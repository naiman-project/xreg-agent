// Warehouse Inventory Artifact
// This artifact tracks stock of items in the warehouse
// Multiple agents can query and modify inventory

package warehouse;

import cartago.*;

public class Inventory extends Artifact {
    
    void init() {
        // Define observable properties
        defineObsProperty("stock_book", 50);      // Books in stock
        defineObsProperty("stock_pen", 100);      // Pens in stock
        defineObsProperty("stock_paper", 200);    // Paper in stock
        defineObsProperty("critical_level", 10);  // When stock is LOW
    }
    
    @OPERATION
    void check_stock(String item, OpFeedbackParam<Integer> quantity) {
        ObsProperty prop = getObsProperty("stock_" + item);
        int current = prop.intValue();
        quantity.set(current);
        signal("stock_checked", item, current);
    }
    
    @OPERATION
    void remove_stock(String item, int amount) {
        ObsProperty prop = getObsProperty("stock_" + item);
        int current = prop.intValue();
        
        if (current >= amount) {
            prop.updateValue(current - amount);
            signal("stock_removed", item, amount);
            System.out.println(" Removed " + amount + " " + item + "s. New stock: " + (current - amount));
        } else {
            signal("insufficient_stock", item, current);
            System.out.println("✗ Not enough stock for " + item + ". Current: " + current + ", Requested: " + amount);
        }
    }
    
    @OPERATION
    void add_stock(String item, int amount) {
        ObsProperty prop = getObsProperty("stock_" + item);
        int current = prop.intValue();
        prop.updateValue(current + amount);
        signal("stock_added", item, amount);
        System.out.println(" Added " + amount + " " + item + "s. New stock: " + (current + amount));
    }
    
    @OPERATION
    void pick_items(String items) {
        for (String pair : items.split(",")) {
            String[] parts = pair.trim().split(":");
            if (parts.length == 2) {
                String item = parts[0].trim();
                int amount = Integer.parseInt(parts[1].trim());
                ObsProperty prop = getObsProperty("stock_" + item);
                int current = prop.intValue();
                if (current >= amount) {
                    prop.updateValue(current - amount);
                    signal("stock_removed", item, amount);
                    System.out.println(" Removed " + amount + " " + item + "(s). New stock: " + (current - amount));
                } else {
                    signal("insufficient_stock", item, current);
                    System.out.println("✗ Not enough stock for " + item + ". Current: " + current + ", Requested: " + amount);
                }
            }
        }
    }

    @OPERATION
    void check_order_feasibility(String items, OpFeedbackParam<Boolean> feasible) {
        boolean canFulfill = true;
        for (String pair : items.split(",")) {
            String[] parts = pair.trim().split(":");
            if (parts.length == 2) {
                String item = parts[0].trim();
                int requested = Integer.parseInt(parts[1].trim());
                ObsProperty prop = getObsProperty("stock_" + item);
                if (prop == null || prop.intValue() < requested) {
                    canFulfill = false;
                    System.out.println("✗ Insufficient stock for " + item +
                        ": available=" + (prop != null ? prop.intValue() : 0) +
                        ", requested=" + requested);
                }
            }
        }
        feasible.set(canFulfill);
    }

    @OPERATION
    void check_critical(String item) {
        ObsProperty stock = getObsProperty("stock_" + item);
        ObsProperty critical = getObsProperty("critical_level");
        
        if (stock.intValue() <= critical.intValue()) {
            signal("low_stock_alert", item, stock.intValue());
            System.out.println("⚠ LOW STOCK ALERT: " + item + " (" + stock.intValue() + ")");
        }
    }
}
