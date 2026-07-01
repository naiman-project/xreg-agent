package warehouse;

import cartago.*;

public class OrderBoard extends Artifact {

    void init() {
        defineObsProperty("current_order",    "none");
        defineObsProperty("order_status",     "idle");
        defineObsProperty("orders_completed",  0);
        System.out.println("[BOARD] OrderBoard ready.");
    }

    // ── Customer: browse catalogue ────────────────────────────────
    @OPERATION
    void get_catalogue() {
        signal("catalogue_viewed");
        System.out.println("[BOARD] Catalogue accessed.");
    }

    // ── Customer: place order ─────────────────────────────────────
    @OPERATION
    void place_order(String orderId, String items) {
        getObsProperty("current_order").updateValue(orderId);
        getObsProperty("order_status").updateValue("placed");
        defineObsProperty("order_placed", true);
        System.out.println("[BOARD] Order placed: " + orderId + " items=" + items);
    }

    // ── Customer: submit payment ──────────────────────────────────
    // Adds both payment_received (triggers manager obligation)
    // and payment_pending (triggers picker prohibition + customer confirm obligation).
    // payment_pending represents the bank verification window.
    @OPERATION
    void submit_payment(String orderId, String items) {
        defineObsProperty("payment_received", true);
        defineObsProperty("payment_pending",  true);
        getObsProperty("order_status").updateValue("payment_pending");
        System.out.println("[BOARD] Payment submitted: " + orderId);
        System.out.println("[BOARD] Bank verification started (payment_pending=true).");
    }

    // ── Manager: check inventory ──────────────────────────────────
    @OPERATION
    void check_inventory(String orderId, String items) {
        System.out.println("[BOARD] Inventory checked for " + orderId + " — stock available.");
    }

    // ── Manager: assign picking task ──────────────────────────────
    @OPERATION
    void assign_picking(String orderId, String items) {
        defineObsProperty("picking_assigned", true);
        getObsProperty("order_status").updateValue("picking");
        System.out.println("[BOARD] Picking assigned: " + orderId
            + " (payment verification still in progress).");
    }

    // ── Manager: confirm payment (bank verification complete) ──────
    // Removes payment_pending:
    //   → n_no_pick_unverified INACTIVATES → picker goal resumes
    //   → n_customer_must_confirm INACTIVATES (maintenance condition gone)
    @OPERATION
    void confirm_payment(String orderId) {
        if (hasObsProperty("payment_pending")) {
            removeObsProperty("payment_pending");
        }
        getObsProperty("order_status").updateValue("payment_confirmed");
        System.out.println("[BOARD] Payment confirmed by bank: " + orderId);
        System.out.println("[BOARD] payment_pending removed → picker resumes, confirm obligation inactivates.");
    }

    // ── Picker: pick items from inventory ─────────────────────────
    // Handled in Inventory artifact — stock_low detected there.

    // ── Picker: deliver items to packing station ──────────────────
    @OPERATION
    void deliver_items(String orderId, String items) {
        defineObsProperty("items_at_station", true);
        getObsProperty("order_status").updateValue("at_packing_station");
        System.out.println("[BOARD] Items at packing station: " + orderId);
    }

    // ── Packer: verify items ──────────────────────────────────────
    @OPERATION
    void verify_items(String orderId, String items) {
        defineObsProperty("items_verified", true);
        System.out.println("[BOARD] Items verified: " + orderId);
    }

    // ── Packer: package order → shipment ready ────────────────────
    // Adds shipment_ready(true) → activates n_no_ship_unverified prohibition on manager.
    @OPERATION
    void package_order(String orderId) {
        defineObsProperty("shipment_ready", true);
        getObsProperty("order_status").updateValue("packed");
        System.out.println("[BOARD] Order packaged: " + orderId
            + " — shipment_ready → n_no_ship_unverified activates on manager.");
    }

    // ── Manager: ship order (called without QC = violation) ───────
    // Manager calls this directly without calling quality_check_done first.
    // The manager then adds ship_without_qc belief → prohibition unfulfilled.
    @OPERATION
    void ship_order(String orderId) {
        defineObsProperty("order_shipped", true);
        getObsProperty("order_status").updateValue("shipped");
        ObsProperty c = getObsProperty("orders_completed");
        c.updateValue(c.intValue() + 1);
        System.out.println("[BOARD] Order shipped: " + orderId
            + " (no QC recorded) → n_notify_customer activates.");
    }

    // ── Manager: notify customer ──────────────────────────────────
    @OPERATION
    void update_shipment_status(String orderId, String status) {
        defineObsProperty("shipment_status", status);
        System.out.println("[BOARD] Customer notified: " + orderId + " status=" + status);
        System.out.println("[BOARD] Order lifecycle complete.");
    }
}
