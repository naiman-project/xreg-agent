// Order Queue Artifact
// This artifact manages pending orders that need to be picked and packed

package warehouse;

import cartago.*;
import java.util.*;

public class OrderQueue extends Artifact {
    
    void init() {
        // Define observable properties
        defineObsProperty("pending_orders", 0);
        defineObsProperty("current_order", "none");
        defineObsProperty("orders_completed", 0);
    }
    
    @OPERATION
    void create_order(String order_id, String items) {
        System.out.println("\n NEW ORDER: " + order_id + " | Items: " + items);
        ObsProperty pending = getObsProperty("pending_orders");
        pending.updateValue(pending.intValue() + 1);
        signal("new_order_created", order_id, items);
    }
    
    @OPERATION
    void assign_order(String order_id, OpFeedbackParam<String> assigned_to) {
        ObsProperty current = getObsProperty("current_order");
        current.updateValue(order_id);
        assigned_to.set(order_id);
        signal("order_assigned", order_id);
        System.out.println("→ Order " + order_id + " assigned for picking");
    }
    
    @OPERATION
    void order_picked(String order_id) {
        signal("order_ready_for_packing", order_id);
        System.out.println("→ Order " + order_id + " picked! Ready for packing");
    }
    
    @OPERATION
    void order_completed(String order_id) {
        ObsProperty pending = getObsProperty("pending_orders");
        ObsProperty completed = getObsProperty("orders_completed");
        
        pending.updateValue(Math.max(0, pending.intValue() - 1));
        completed.updateValue(completed.intValue() + 1);
        getObsProperty("current_order").updateValue("none");
        
        signal("order_shipped", order_id);
        System.out.println(" Order " + order_id + " COMPLETED!");
    }
}
