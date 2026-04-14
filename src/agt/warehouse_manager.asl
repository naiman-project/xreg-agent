
!manage_warehouse.
has_authority.
+!manage_warehouse <-
    !create_order_1;
    !create_order_2;
    !create_order_3;
    !create_order_4;
    !monitor_operations.

+!create_order_1 <-
    !create_order("ORDER-001", "book:200,pen:5").

+!create_order_2 <-
    !create_order("ORDER-002", "pen:6,paper:5").

+!create_order_3 <-
    !create_order("ORDER-003", "book:7,pen:3,paper:5").

+!create_order_4 <-
    !create_order("ORDER-004", "book:43").

+!create_order(OrderId, Items) <-
    check_order_feasibility(Items, Feasible)[artifact_id(AId)];
    !submit_if_feasible(OrderId, Items, Feasible).

+!submit_if_feasible(OrderId, Items, true) <-
    create_order(OrderId, Items)[artifact_id(AId)].

+!submit_if_feasible(OrderId, Items, false) <-
    .print("[MANAGER] ORDER REJECTED - out of stock for: ", OrderId, " (", Items, ")").

+!monitor_operations <-
    !check_pending_orders;
    !monitor_stock_levels.

+!check_pending_orders <-
    .print("[MANAGER] Waiting for orders to be processed...").

+!monitor_stock_levels <-
    !check_book_stock;
    !check_pen_stock;
    !check_paper_stock.

+!check_book_stock <-
    check_critical("book")[artifact_id(AId)].

+!check_pen_stock <-
    check_critical("pen")[artifact_id(AId)].

+!check_paper_stock <-
    check_critical("paper")[artifact_id(AId)].

+low_stock_alert(Item, CurrentStock) <-
    .print("[MANAGER] Low stock on: ", Item, " | Current: ", CurrentStock).

+!replenish_stock(Item) : active(permission(warehouse_manager, n_manager_can_replenish, manage_stock, _)) <-
    .print("[MANAGER] Permission confirmed replenishing ", Item, "...");
    add_stock(Item, 100)[artifact_id(AId)];
    .print("[MANAGER] Replenishment complete for: ", Item).

+!replenish_stock(Item) <-
    .print("[MANAGER] No permission to replenish ", Item, " aborting").

+order_shipped(OrderId) <-
    .print("[MANAGER] Confirmed shipment: ", OrderId).

+new_order_created(OrderId, Items) <-
    .print("[MANAGER] New order received: ", OrderId).

// Norm handlers

-!replenish_stock(Item) <-
    .print("[MANAGER] PROHIBITION replenish_stock blocked for: ", Item).

+active(obligation(Ag, Norm, What, Deadline)) : .my_name(Ag) <-
    .print("[MANAGER] OBLIGATION from norm ", Norm, " must achieve: ", What, " by ", Deadline);
    !What.

+active(permission(Ag, Norm, What, Deadline)) : .my_name(Ag) <-
    .print("[MANAGER] PERMISSION granted by norm ", Norm, " allowed to: ", What).

+!halt_operations <-
    .print("[MANAGER] SANCTION halt_operations triggered! Stopping all new orders.");
    -has_authority;
    +warehouse_halted.

+sanction(Ag, permission_punish) : .my_name(Ag) <-
    .print("[", Ag, "] SANCTION permission_punish (permission test)").

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
