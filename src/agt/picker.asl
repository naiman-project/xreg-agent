!picker_start.
+!picker_start <- .print("[PICKER] Ready.").

+picking_assigned(true) <-
    .print("[PICKER] n_picker_must_pick active.");
    !deliver_to_packing_station("ORDER-001","book:3,pen:2").

+!deliver_to_packing_station(OrderId, Items) <-
    .print("[PICKER] Picking ", OrderId);
    !use_forklift(OrderId);
    .print("[PICKER] Locating items on shelves...");
    .wait(2000);
    .print("[PICKER] Loading cart...");
    .wait(2000);
    .print("[PICKER] Delivering to packing station...");
    deliver_items(OrderId, Items)[artifact_id(B)];
    +deliver_to_packing_station("ORDER-001","book:3,pen:2");   // aim belief → n_picker_must_pick fulfilled
    .print("[PICKER] Items delivered — n_picker_must_pick fulfilled.").
-!deliver_to_packing_station(OrderId, Items) <-
    .print("[PICKER] deliver_to_packing_station failed/suspended for ", OrderId).

+!use_forklift(OrderId) <-
    .print("[PICKER] Using DAMAGED forklift — violates n_no_damaged_forklift.");
    operate_forklift(OrderId)[artifact_id(B)];
    +use_forklift("ORDER-001");    // aim belief → n_no_damaged_forklift UNFULFILLED (violation)
    .print("[PICKER] Forklift used — violation registered.").
-!use_forklift(OrderId) <- .print("[PICKER] use_forklift failed.").

+safety_inspection(true) <-
    .print("[PICKER] Inspection started — suspending goal.");
    .suspend(deliver_to_packing_station(_,_)).

-safety_inspection(true) <-
    .print("[PICKER] Inspection ended — resuming goal.");
    .resume(deliver_to_packing_station(_,_)).

+sanction(_, equipment_misuse_penalty) <-
    .print("[PICKER] *** SANCTION: equipment_misuse_penalty ***").

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
