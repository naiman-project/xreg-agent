
packer_status(idle).
orders_packed(0).
current_task("").

!packer_main.

+!packer_main <-
    .print("[PACKER] Starting up...");
    +packer_status(ready);
    -packer_status(idle);
    .wait(3000);
    !forbidden_done;
    !wait_for_work.

+!forbidden_done <-
    .print("[PACKER] Doing forbidden action...");
    +forbidden_done.

+!wait_for_work <-
    .print("[PACKER] Ready to pack orders...").

+order_ready_for_packing(OrderId) <-
    .print("[PACKER] Order ready to pack: ", OrderId);
    !pack_order(OrderId).

+!pack_order(OrderId) <-
    .print("[PACKER] Received order to pack: ", OrderId);
    +current_task(OrderId);
    -packer_status(ready);
    +packer_status(packing);
    !do_packing(OrderId).

+!do_packing(OrderId) <-
    .print("[PACKER] Packing order: ", OrderId);
    !prepare_box;
    !arrange_items;
    !seal_box;
    !generate_label;
    !ship_order(OrderId).

+!prepare_box <-
    .print("[PACKER] Preparing box...").

+!arrange_items <-
    .print("[PACKER] Arranging items inside...").

+!seal_box <-
    .print("[PACKER] Sealing box...").

+!generate_label <-
    .print("[PACKER] Generating shipping label...").

+!ship_order(OrderId) <-
    .print("[PACKER] Order packed and ready to ship!");
    order_completed(OrderId)[artifact_id(AId)];
    -current_task(OrderId);
    -packer_status(packing);
    +packer_status(idle);
    +orders_packed(1);
    .print("[PACKER] Order ", OrderId, " shipped!").

// Norm handlers

+active(obligation(Ag, Norm, What, Deadline)) : .my_name(Ag) <-
    .print("[PACKER] OBLIGATION from norm ", Norm, " must achieve: ", What, " by ", Deadline).

+active(permission(Ag, Norm, What, Deadline)) : .my_name(Ag) <-
    .print("[PACKER] PERMISSION granted by norm ", Norm, " allowed to: ", What).

+!halt_operations <-
    .print("[PACKER] SANCTION halt_operations triggered!").

+!warned <-
    .print("[PACKER] SANCTION warned triggered!").
+sanction(Ag, perm_punish) : .my_name(Ag) <-
    .print("[", Ag, "] SANCTION perm_punish (permission test)").

+sanction(Ag, punished) : .my_name(Ag) <-
    .print("[", Ag, "] SANCTION — punished").

+sanction(Ag, punished2) : .my_name(Ag) <-
    .print("[", Ag, "] SANCTION — punished2").

+sanction(Ag, proh_punished) : .my_name(Ag) <-
    .print("[", Ag, "] SANCTION — proh_punished").

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
