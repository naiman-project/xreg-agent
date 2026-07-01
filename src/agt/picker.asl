
!picker_start.

+!picker_start <-
    .print("[PICKER] Ready at picking station.").

// ── Picking assigned → start delivery goal ────────────────────────
+picking_assigned(true) <-
    .print("[PICKER] Picking assigned — n_picker_must_pick active.");
    !deliver_to_packing_station("ORDER-001","book:3,pen:2").

+!deliver_to_packing_station(OrderId, Items) <-
    // Payment verification may still be in progress when picking is assigned.
    // If payment_pending is true, suspend until bank confirms.
    // This is standard warehouse practice: do not pick for unconfirmed orders.
    if (payment_pending(true)) {
        .print("[PICKER] Payment verification in progress — suspending pick until confirmed.");
        .suspend(deliver_to_packing_station("ORDER-001","book:3,pen:2"))
    };
    .print("[PICKER] Payment confirmed. Picking ", OrderId, " items: ", Items);
    pick_items(Items)[artifact_id(InvId)];
    .print("[PICKER] Items collected. Delivering to packing station...");
    deliver_items(OrderId, Items)[artifact_id(BoardId)];
    +deliver_to_packing_station("ORDER-001","book:3,pen:2");  // aim → n_picker_must_pick FULFILLED
    .print("[PICKER] Items delivered — n_picker_must_pick fulfilled.").
-!deliver_to_packing_station(OrderId, Items) <-
    .print("[PICKER] Delivery failed or suspended for ", OrderId).

// ── Payment confirmed → resume suspended pick goal ────────────────
// Fires when manager calls confirm_payment and removes payment_pending.
-payment_pending(true) <-
    .print("[PICKER] Bank confirmed payment. Resuming pick goal.");
    .resume(deliver_to_packing_station("ORDER-001","book:3,pen:2")).

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
