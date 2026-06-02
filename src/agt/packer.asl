!packer_start.
+!packer_start <- .print("[PACKER] Ready.").

+items_at_station(true) <-
    .print("[PACKER] Items arrived — n_packer_must_verify active.");
    !verify_received_items("ORDER-001","book:3,pen:2").

+!verify_received_items(OrderId, Items) <-
    .print("[PACKER] Verifying items for ", OrderId);
    .wait(1000);
    verify_items(OrderId, Items)[artifact_id(B)];
    +verify_received_items("ORDER-001","book:3,pen:2");   // aim belief → n_packer_must_verify fulfilled
    .print("[PACKER] Items verified — n_packer_must_verify fulfilled.").
-!verify_received_items(OrderId, Items) <- .print("[PACKER] verify_received_items failed.").

+items_verified(true) <-
    .print("[PACKER] n_packer_must_pack active.");
    !package_and_prepare("ORDER-001").

+!package_and_prepare(OrderId) <-
    .print("[PACKER] Packaging ", OrderId);
    .wait(1500);
    package_order(OrderId)[artifact_id(B)];
    +package_and_prepare("ORDER-001");    // aim belief → n_packer_must_pack fulfilled
    .print("[PACKER] Packaged — n_packer_must_pack fulfilled.").
-!package_and_prepare(OrderId) <- .print("[PACKER] package_and_prepare failed.").

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
