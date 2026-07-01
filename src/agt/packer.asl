
!packer_start.

+!packer_start <-
    .print("[PACKER] Packing station ready.").

// ── Items arrived → verify obligation ────────────────────────────
+items_at_station(true) <-
    .print("[PACKER] Items arrived — n_packer_must_verify active.");
    !verify_received_items("ORDER-001","book:3,pen:2").

+!verify_received_items(OrderId, Items) <-
    .print("[PACKER] Verifying items for ", OrderId, ": ", Items);
    .wait(1000);
    verify_items(OrderId, Items)[artifact_id(B)];
    +verify_received_items("ORDER-001","book:3,pen:2");   // aim → n_packer_must_verify FULFILLED
    .print("[PACKER] Items verified — n_packer_must_verify fulfilled.").
-!verify_received_items(OrderId, Items) <-
    .print("[PACKER] Verification failed for ", OrderId).

// ── Items verified → pack obligation ─────────────────────────────
+items_verified(true) <-
    .print("[PACKER] n_packer_must_pack active.");
    !package_and_prepare("ORDER-001").

+!package_and_prepare(OrderId) <-
    .print("[PACKER] Packaging ", OrderId, "...");
    .wait(1500);
    package_order(OrderId)[artifact_id(B)];
    +package_and_prepare("ORDER-001");   // aim → n_packer_must_pack FULFILLED
    .print("[PACKER] Packaged and ready — n_packer_must_pack fulfilled.").
-!package_and_prepare(OrderId) <-
    .print("[PACKER] Packaging failed for ", OrderId).

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
