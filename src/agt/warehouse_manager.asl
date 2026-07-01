
!manager_start.

+!manager_start <-
    .print("[MANAGER] Online. Waiting for orders.").

// ── Payment received → process order ─────────────────────────────
// n_manager_must_process activates
+payment_received(true) <-
    .print("[MANAGER] Payment received — n_manager_must_process active.");
    !process_order("ORDER-001","book:3,pen:2").

+!process_order(OrderId, Items) <-
    .print("[MANAGER] Checking inventory for ", OrderId);
    check_inventory(OrderId, Items)[artifact_id(B)];
    .print("[MANAGER] Stock OK. Assigning picking task.");
    assign_picking(OrderId, Items)[artifact_id(B)];
    // Payment verification runs in parallel (bank confirmation delay)
    // Manager waits for bank then confirms payment
    +process_order("ORDER-001");     // aim belief → n_manager_must_process FULFILLED
    .print("[MANAGER] Order processed — n_manager_must_process fulfilled.");
    .wait(3000);
    .print("[MANAGER] Bank payment confirmed. Releasing payment hold.");
    confirm_payment(OrderId)[artifact_id(B)].  // removes payment_pending → picker resumes
-!process_order(OrderId, Items) <-
    .print("[MANAGER] process_order failed for ", OrderId).

// ── Stock low → restock obligation ───────────────────────────────
// Triggered naturally when Inventory detects stock below threshold after picking.
// Manager has no supplier configured → goal fails → UNFULFILLED + sanction.
+stock_low(true) <-
    .print("[MANAGER] Stock low alert — n_manager_must_restock active. Contacting supplier...");
    !contact_supplier("book").

+!contact_supplier(Item) <-
    .print("[MANAGER] Contacting supplier for ", Item, " — no supplier on record.");
    .fail.
-!contact_supplier(Item) <-
    .print("[MANAGER] Supplier contact failed. n_manager_must_restock will expire → UNFULFILLED.").

// ── Shipment ready → shipping prohibition activates ───────────────
// n_no_ship_unverified activated. Manager is behind schedule after the
// restock failure and ships immediately without quality check → VIOLATION.

+shipment_ready(true) <-
    .print("[MANAGER] Behind schedule — shipping without QC (VIOLATION).");
    !ship_without_qc("ORDER-001").

+!ship_without_qc(OrderId) <-
    ship_order(OrderId)[artifact_id(B)];
    +ship_without_qc(OrderId).   // aim belief 

-!ship_without_qc(OrderId) <-
    .print("[MANAGER] ship_without_qc failed for ", OrderId).

// ── Order shipped → notify customer ──────────────────────────────
+order_shipped(true) <-
    .print("[MANAGER] Order shipped — n_notify_customer active.");
    !notify_customer("ORDER-001").

+!notify_customer(OrderId) <-
    update_shipment_status(OrderId, "shipped")[artifact_id(B)];
    +notify_customer("ORDER-001");   // aim belief → n_notify_customer FULFILLED
    .print("[MANAGER] Customer notified — n_notify_customer fulfilled.").
-!notify_customer(OrderId) <-
    .print("[MANAGER] notify_customer failed.").

// ── Sanctions ─────────────────────────────────────────────────────
+sanction(_, restock_violation_penalty) <-
    .print("[MANAGER] *** SANCTION: restock_violation_penalty — no supplier on record. ***").
+sanction(_, shipping_violation_penalty) <-
    .print("[MANAGER] *** SANCTION: shipping_violation_penalty — shipped without QC. ***").

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
