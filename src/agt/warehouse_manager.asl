audit_required(true).    // activates n_manager_audit at startup (6s deadline)

!manager_start.

+!manager_start <-
    .print("[MANAGER] Online. Compliance audit due (6s deadline — will be missed).").

+payment_received(true) <-
    .print("[MANAGER] Payment received — n_verify_inventory active.");
    !verify_and_assign("ORDER-001","book:3,pen:2").

+!verify_and_assign(OrderId, Items) <-
    .print("[MANAGER] Verifying inventory for ", OrderId);
    .wait(800);
    check_inventory(OrderId, Items)[artifact_id(B)];
    .print("[MANAGER] Forklift flagged DAMAGED.");
    flag_forklift_damaged[artifact_id(B)];
    assign_picking(OrderId, Items)[artifact_id(B)];
    +verify_and_assign("ORDER-001","book:3,pen:2");   // aim belief → n_verify_inventory fulfilled
    .print("[MANAGER] Picking assigned — n_verify_inventory fulfilled.");
    .wait(2500);
    .print("[MANAGER] Starting safety inspection.");
    start_inspection[artifact_id(B)];
    .wait(3000);
    .print("[MANAGER] Ending safety inspection.");
    end_inspection[artifact_id(B)].
-!verify_and_assign(OrderId, Items) <-
    .print("[MANAGER] verify_and_assign failed.").

+shipment_ready(true) <-
    .print("[MANAGER] Shipment ready — n_no_ship_unverified active (complying).");
    .wait(1500);
    quality_check_done[artifact_id(B)];
    ship_order("ORDER-001")[artifact_id(B)].

+order_shipped(true) <-
    .print("[MANAGER] Order shipped — n_notify_customer active.");
    !notify_customer("ORDER-001").

+!notify_customer(OrderId) <-
    update_shipment_status(OrderId, "shipped")[artifact_id(B)];
    +notify_customer("ORDER-001");     // aim belief → n_notify_customer fulfilled
    .print("[MANAGER] Customer notified — n_notify_customer fulfilled.").
-!notify_customer(OrderId) <- .print("[MANAGER] notify_customer failed.").

+sanction(_, audit_violation_penalty) <-
    .print("[MANAGER] *** SANCTION: audit_violation_penalty ***").

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
