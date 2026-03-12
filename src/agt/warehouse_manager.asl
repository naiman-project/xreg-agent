// Warehouse Manager Agent
// Responsible for: creating orders, monitoring stock, coordinating other agents

// Initial beliefs
has_authority.           // Manager has authority to create orders

// Initial goal
!manage_warehouse.
// ===========================================
// MAIN MANAGER GOAL
// ===========================================

+!manage_warehouse <-
    //!create_order_1;
    !create_order_2;
    !create_order_3;
    !monitor_operations.

+!create_order_1 <-
    !create_order("ORDER-001", "book:200,pen:5").

+!create_order_2 <- 
    !create_order("ORDER-002", "pen:6,paper:5").

+!create_order_3 <- 
    !create_order("ORDER-003", "book:7,pen:3,paper:5").

// Generic order creation — check stock before submitting
+!create_order(OrderId, Items) <-
    check_order_feasibility(Items, Feasible)[artifact_id(AId)];
    !submit_if_feasible(OrderId, Items, Feasible).

+!submit_if_feasible(OrderId, Items, true) <-
    create_order(OrderId, Items)[artifact_id(AId)].

+!submit_if_feasible(OrderId, Items, false) <-
    .print("[MANAGER] ✗ ORDER REJECTED - out of stock for: ", OrderId, " (", Items, ")").

// ===========================================
// MONITOR OPERATIONS
// ===========================================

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

// ===========================================
// RESPOND TO STOCK ALERTS
// ===========================================

+low_stock_alert(Item, CurrentStock) <-
    .print("[MANAGER ALERT] ⚠ Low stock on: ", Item, " | Current: ", CurrentStock).

// PERMISSION CHECK: manager only replenishes if norm n_manager_can_replenish
// granted permission(warehouse_manager, n_manager_can_replenish, manage_stock, _).
// This fires when has_authority is in manager's belief base (it always is).
+!replenish_stock(Item) : active(permission(warehouse_manager, n_manager_can_replenish, manage_stock, _)) <-
    .print("[MANAGER]  Permission confirmed — replenishing ", Item, "...");
    add_stock(Item, 100)[artifact_id(AId)];
    .print("[MANAGER]  Replenishment complete for: ", Item).

// Fallback: no permission granted — refuse to replenish
+!replenish_stock(Item) <-
    .print("[MANAGER] ✗ No permission to replenish ", Item, " — aborting").

// ===========================================
// RESPOND TO COMPLETED ORDERS
// ===========================================

+order_shipped(OrderId) <- 
    .print("[MANAGER] Confirmed shipment: ", OrderId).

// ===========================================
// RESPOND TO NEW ORDERS (notify picker)
// ===========================================

// Manager perceives the signal too — picker reacts to it directly via its own +new_order_created plan
+new_order_created(OrderId, Items) <-
    .print("[MANAGER] New order received: ", OrderId).

// ===========================================
// NORM STATE HANDLERS
// ===========================================

// OBLIGATION handler — fires when NPL creates an obligation for manager
// (e.g. n_must_replenish_book when stock_book hits 0)
+active(obligation(Ag, Norm, What, Deadline)) : .my_name(Ag) <-
    .print("[MANAGER] OBLIGATION from norm ", Norm, " — must achieve: ", What, " by ", Deadline);
    !What.

// PERMISSION handler — fires when NPL grants a permission to manager
// (e.g. n_manager_can_replenish when has_authority is true)
+active(permission(Ag, Norm, What, Deadline)) : .my_name(Ag) <-
    .print("[MANAGER] PERMISSION granted by norm ", Norm, " — allowed to: ", What).

// ===========================================
// INCLUDES
// ===========================================
{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
