// Picker Agent
// Responsible for: picking items from inventory for orders

// Initial beliefs  
picker_status(idle).         // Current status
items_picked(0).             // Counter of items picked
current_order("").           // Current order being picked

// Initial goals
!picker_main.
// ===========================================
// MAIN PICKER GOAL
// ===========================================

+!picker_main <- 
    .print("[PICKER] Starting up...");
    +picker_status(ready);
    -picker_status(idle);
    !wait_for_orders.

// ===========================================
// WAIT FOR ORDERS
// ===========================================

+!wait_for_orders <- 
    .print("[PICKER] Waiting for orders to pick...").

// ===========================================
// REACT TO NEW ORDER SIGNAL FROM ARTIFACT
// order_queue signals new_order_created when manager calls create_order.
// This bridges the artifact event into a picker goal.
// ===========================================

+new_order_created(OrderId, Items) <-
    .print("[PICKER]  New order signal received: ", OrderId);
    !pick_order(OrderId, Items).

// ===========================================
// RECEIVE ORDER FROM MANAGER
// ===========================================

+!pick_order(OrderId, Items) <- 
    .print("[PICKER]  Received order: ", OrderId);
    .print("[PICKER] Items needed: ", Items);
    +current_order(OrderId);
    -picker_status(ready);
    +picker_status(picking);
    !parse_and_pick_items(Items, OrderId).

// ===========================================
// PICK ITEMS (simplified - each item requires action)
// ===========================================

// Delegate all parsing and removal to the Inventory artifact in one call
+!parse_and_pick_items(Items, OrderId) <-
    .print("[PICKER] Starting to pick items from inventory...");
    pick_items(Items)[artifact_id(AId)];
    .print("[PICKER]  All items picked for: ", OrderId);
    !complete_order(OrderId).

+!pick_item(Item, Quantity, OrderId) <- 
    .print("[PICKER] Picking ", Quantity, " ", Item, "(s)...");
    remove_stock(Item, Quantity)[artifact_id(AId)];
    +items_picked(1);
    .print("[PICKER]  Picked: ", Quantity, " ", Item, "(s)").

// ===========================================
// COMPLETE PICKING - NOTIFY PACKER
// ===========================================

+!complete_order(OrderId) <-
    .print("[PICKER]  All items picked for: ", OrderId);
    order_picked(OrderId)[artifact_id(AId)];
    -current_order(OrderId);
    -picker_status(picking);
    +picker_status(idle).
    // norm n_pack fires in packer's NPL interpreter via order_ready_for_packing signal

// ===========================================
// NORM PROHIBITION FAILURE HANDLER
// Fires when n_no_pick_zero_* or n_no_concurrent_pick blocks pick_order.
// ===========================================

-!pick_order(OrderId, Items) <-
    .print("[PICKER] PROHIBITION — pick_order blocked for: ", OrderId, " (stock=0 or already picking)").

// ===========================================
// NORM OBLIGATION HANDLER (currently no obligations target picker)
// ===========================================

+active(obligation(Ag, Norm, What, Deadline)) : .my_name(Ag) <-
    .print("[PICKER] OBLIGATION from norm ", Norm, " — must achieve: ", What, " by ", Deadline);
    !What.

// ===========================================
// INCLUDES
// ===========================================

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
