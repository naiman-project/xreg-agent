
picker_status(idle).
items_picked(0).
current_order("").

!picker_main.

+!picker_main <-
    .print("[PICKER] Starting up...");
    +picker_status(ready);
    -picker_status(idle);
    !wait_for_orders.

+!wait_for_orders <-
    .print("[PICKER] Waiting for orders to pick...").

+new_order_created(OrderId, Items) <-
    .print("[PICKER] New order signal received: ", OrderId);
    !pick_order(OrderId, Items).

+!pick_order(OrderId, Items) <-
    .print("[PICKER] Received order: ", OrderId);
    .print("[PICKER] Items needed: ", Items);
    +current_order(OrderId);
    -picker_status(ready);
    +picker_status(picking);
    !parse_and_pick_items(Items, OrderId).

+!parse_and_pick_items(Items, OrderId) <-
    .print("[PICKER] Starting to pick items from inventory...");
    pick_items(Items)[artifact_id(AId)];
    .print("[PICKER] All items picked for: ", OrderId);
    !complete_order(OrderId).

+!pick_item(Item, Quantity, OrderId) <-
    .print("[PICKER] Picking ", Quantity, " ", Item, "(s)...");
    remove_stock(Item, Quantity)[artifact_id(AId)];
    +items_picked(1);
    .print("[PICKER] Picked: ", Quantity, " ", Item, "(s)").

+!complete_order(OrderId) <-
    .print("[PICKER] All items picked for: ", OrderId);
    order_picked(OrderId)[artifact_id(AId)];
    -current_order(OrderId);
    -picker_status(picking);
    +picker_status(idle).

// Norm handlers

-!pick_order(OrderId, Items) <-
    .print("[PICKER] PROHIBITION — n_no_pick_zero_stock blocked pick_order for: ", OrderId).

+active(obligation(Ag, Norm, What, Deadline)) : .my_name(Ag) <-
    .print("[PICKER] OBLIGATION from norm ", Norm, " — must achieve: ", What, " by ", Deadline);
    !What.

+active(permission(Ag, Norm, What, Deadline)) : .my_name(Ag) <-
    .print("[PICKER] PERMISSION granted by norm ", Norm, " — allowed to: ", What).

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
