// Packer Agent
// Responsible for: packing orders and shipping 
// Initial beliefs

packer_status(idle).         // Current status
orders_packed(0).            // Counter of orders packed
current_task("").            // Current order being packed

// Initial goal
!packer_main.

// ===========================================
// MAIN PACKER GOAL
// ===========================================
 
+!packer_main <- 
    .print("[PACKER] Starting up...");
    +packer_status(ready);
    -packer_status(idle);
    !wait_for_work.

// ===========================================
// WAIT FOR WORK
// ===========================================

+!wait_for_work <- 
    .print("[PACKER] Ready to pack orders...").

// ===========================================
// REACT TO ORDER-READY SIGNAL FROM ARTIFACT
// order_queue signals order_ready_for_packing when picker calls order_picked.
// This bridges the artifact event into a packer goal.
// ===========================================

+order_ready_for_packing(OrderId) <-
    .print("[PACKER]  Order ready to pack: ", OrderId);
    !pack_order(OrderId).

// ===========================================
// RECEIVE ORDER FROM PICKER
// ===========================================

+!pack_order(OrderId) <- 
    .print("[PACKER]  Received order to pack: ", OrderId);
    +current_task(OrderId);
    -packer_status(ready);
    +packer_status(packing);
    !do_packing(OrderId).

// ===========================================
// PERFORM PACKING
// ===========================================

+!do_packing(OrderId) <- 
    .print("[PACKER] Packing order: ", OrderId);
    !prepare_box;
    !arrange_items;
    !seal_box;
    !generate_label;
    !ship_order(OrderId).

+!prepare_box <- 
    .print("[PACKER]  Preparing box...").

+!arrange_items <- 
    .print("[PACKER] Arranging items inside...").

+!seal_box <- 
    .print("[PACKER] Sealing box...").

+!generate_label <- 
    .print("[PACKER] Generating shipping label...").

// ===========================================
// SHIP ORDER - MARK AS COMPLETE
// ===========================================

+!ship_order(OrderId) <- 
    .print("[PACKER]  Order packed and ready to ship!");
    order_completed(OrderId)[artifact_id(AId)];
    -current_task(OrderId);
    -packer_status(packing);
    +packer_status(idle);
    +orders_packed(1);
    .print("[PACKER] Order ", OrderId, " shipped!").

// ===========================================
// NORM OBLIGATION HANDLER

// ===========================================

+active(obligation(Ag, Norm, What, Deadline)) : .my_name(Ag) <-
    .print("[PACKER] Norm ", Norm, " active — must achieve: ", What, " (deadline: ", Deadline, ")").
// ===========================================
// ===========================================

-!create_order(OrderId, Items) <-
    .print("[PACKER] ✗ Norm violation blocked: not authorised to create order ", OrderId).

// ===========================================
// INCLUDES
// ===========================================

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
