package warehouse;

import cartago.*;

/**
 * OrderBoard — central shared artifact for the complete warehouse test case.
 *
 * Norm-triggering observable properties use boolean true so the beliefs are
 * ground terms (e.g. order_placed(true)) that NPL conditions match exactly.
 *
 * Property → norm activation:
 *   order_placed(true)      → n_customer_must_pay, n_customer_must_confirm
 *   payment_received(true)  → n_verify_inventory
 *   forklift_damaged(true)  → n_no_damaged_forklift   (picker)
 *   picking_assigned(true)  → n_picker_must_pick
 *   safety_inspection(true) → n_no_pick_inspection
 *   items_at_station(true)  → n_packer_must_verify
 *   items_verified(true)    → n_packer_must_pack
 *   shipment_ready(true)    → n_no_ship_unverified    (manager)
 *   order_shipped(true)     → n_notify_customer
 */
public class OrderBoard extends Artifact {

    void init() {
        defineObsProperty("current_order",    "none");
        defineObsProperty("order_status",     "idle");
        defineObsProperty("orders_completed",  0);
        System.out.println("[BOARD] OrderBoard ready.");
    }

    // ── Customer: place order ─────────────────────────────────────
    @OPERATION
    void place_order(String orderId, String items) {
        getObsProperty("current_order").updateValue(orderId);
        getObsProperty("order_status").updateValue("placed");
        defineObsProperty("order_placed", true);
        System.out.println("[BOARD] Order placed: " + orderId + " items=" + items);
    }

    // ── Customer: browse catalogue ────────────────────────────────
    @OPERATION
    void get_catalogue() {
        signal("catalogue_viewed");
        System.out.println("[BOARD] Catalogue accessed by customer.");
    }

    // ── Customer: submit payment ──────────────────────────────────
    @OPERATION
    void submit_payment(String orderId, String items) {
        defineObsProperty("payment_received", true);
        getObsProperty("order_status").updateValue("paid");
        System.out.println("[BOARD] Payment received: " + orderId);
    }

    // ── Customer: finalize order (leaving) ───────────────────────
    // Removes order_placed so n_customer_must_confirm loses its activation
    // condition and is INACTIVATED (the customer never confirmed the address).
    @OPERATION
    void finalize_order(String orderId) {
        if (hasObsProperty("order_placed")) {
            removeObsProperty("order_placed");
        }
        getObsProperty("order_status").updateValue("finalized");
        System.out.println("[BOARD] Order finalized (order_placed removed): " + orderId);
    }

    // ── Manager: check inventory ──────────────────────────────────
    @OPERATION
    void check_inventory(String orderId, String items) {
        System.out.println("[BOARD] Inventory checked for " + orderId + " — stock available.");
    }

    // ── Manager: flag forklift as damaged ────────────────────────
    @OPERATION
    void flag_forklift_damaged() {
        defineObsProperty("forklift_damaged", true);
        System.out.println("[BOARD] Forklift flagged DAMAGED → n_no_damaged_forklift activates on picker.");
    }

    // ── Manager: assign picking task ──────────────────────────────
 @OPERATION
    void assign_picking(String orderId, String items) {
        defineObsProperty("picking_assigned", true);
        getObsProperty("order_status").updateValue("picking");
        // State deadline for n_manager_audit: shift ends when picking is assigned
        defineObsProperty("shift_ended", true);
        System.out.println("[BOARD] Picking assigned: " + orderId);
        System.out.println("[BOARD] Shift ended → n_manager_audit state deadline fires.");
    }

    // ── Manager: start / end safety inspection ────────────────────
    @OPERATION
    void start_inspection() {
        defineObsProperty("safety_inspection", true);
        System.out.println("[BOARD] Safety inspection started.");
    }

    @OPERATION
    void end_inspection() {
        if (hasObsProperty("safety_inspection")) {
            removeObsProperty("safety_inspection");
        }
        System.out.println("[BOARD] Safety inspection ended.");
    }

    // ── Picker: operate forklift (the prohibited act) ─────────────
    @OPERATION
    void operate_forklift(String orderId) {
        System.out.println("[BOARD] Forklift operated for " + orderId + " (prohibited — violation).");
        signal("forklift_operated", orderId);
    }

    // ── Picker: deliver items to packing station ──────────────────
    @OPERATION
    void deliver_items(String orderId, String items) {
        defineObsProperty("items_at_station", true);
        getObsProperty("order_status").updateValue("at_packing_station");
        System.out.println("[BOARD] Items delivered to packing station: " + orderId);
    }

    // ── Packer: verify received items ─────────────────────────────
    @OPERATION
    void verify_items(String orderId, String items) {
        defineObsProperty("items_verified", true);
        System.out.println("[BOARD] Items verified by packer: " + orderId);
    }

    // ── Packer: package order → shipment ready ────────────────────
    @OPERATION
    void package_order(String orderId) {
        defineObsProperty("shipment_ready", true);
        getObsProperty("order_status").updateValue("packed");
        System.out.println("[BOARD] Order packaged: " + orderId + " → shipment_ready (n_no_ship_unverified activates).");
    }

    // ── Manager: record quality check ─────────────────────────────
    @OPERATION
    void quality_check_done() {
        defineObsProperty("quality_checked", true);
        System.out.println("[BOARD] Quality check recorded.");
    }

    // ── Manager: ship order ───────────────────────────────────────
    @OPERATION
    void ship_order(String orderId) {
        defineObsProperty("order_shipped", true);
        getObsProperty("order_status").updateValue("shipped");
        ObsProperty c = getObsProperty("orders_completed");
        c.updateValue(c.intValue() + 1);
        System.out.println("[BOARD] Order shipped: " + orderId + " → n_notify_customer activates.");
    }

    // ── Manager: update customer with shipment status ─────────────
    @OPERATION
    void update_shipment_status(String orderId, String status) {
        defineObsProperty("shipment_status", status);
        System.out.println("[BOARD] Customer notified: " + orderId + " status=" + status);
        System.out.println("[BOARD] Order lifecycle complete.");
    }
}
