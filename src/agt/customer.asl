registered_customer.     // activates n_customer_may_browse permission

!start_shopping.

+!start_shopping <-
    .print("[CUSTOMER] Registered — n_customer_may_browse permission active.");
    !browse_catalogue;
    .wait(1500);
    .print("[CUSTOMER] Placing order (3x book, 2x pen).");
    place_order("ORDER-001","book:3,pen:2")[artifact_id(B)];
    .wait(800);
    !pay_for_order("ORDER-001","book:3,pen:2").

+!browse_catalogue <-
    get_catalogue[artifact_id(B)];
    .print("[CUSTOMER] Catalogue browsed.").
-!browse_catalogue <- .print("[CUSTOMER] Catalogue browse failed.").

+!pay_for_order(OrderId, Items) <-
    .print("[CUSTOMER] Paying for ", OrderId);
    submit_payment(OrderId, Items)[artifact_id(B)];
    +pay_for_order("ORDER-001","book:3,pen:2");    // aim belief → n_customer_must_pay fulfilled
    .print("[CUSTOMER] Payment complete — n_customer_must_pay fulfilled.");
    .wait(8000);
    .print("[CUSTOMER] Leaving — removing order_placed → n_customer_must_confirm inactivated.");
    finalize_order("ORDER-001")[artifact_id(B)];  // removes order_placed maintenance → norm inactive
    .wait(500);
    .print("[CUSTOMER] Removing registration — n_customer_may_browse inactivated.");
    -registered_customer.
-!pay_for_order(OrderId, Items) <-
    .print("[CUSTOMER] Payment failed for ", OrderId).

+shipment_status(Status) <-
    .print("[CUSTOMER] Shipment update: status=", Status).

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
