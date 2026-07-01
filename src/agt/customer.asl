
registered_customer.      // → n_customer_may_browse PERMISSION activated

!start_shopping.

+!start_shopping <-
    .print("[CUSTOMER] Arrived. Browsing permission active.");
    !browse_catalogue;
    .wait(1500);
    .print("[CUSTOMER] Placing order: 3x book, 2x pen.");
    place_order("ORDER-001","book:3,pen:2")[artifact_id(B)];
    .wait(800);
    .print("[CUSTOMER] Submitting payment.");
    !pay_for_order("ORDER-001","book:3,pen:2").

+!browse_catalogue <-
    get_catalogue[artifact_id(B)];
    .print("[CUSTOMER] Catalogue viewed.").
-!browse_catalogue <-
    .print("[CUSTOMER] Catalogue unavailable.").

// Fulfils n_customer_must_pay
+!pay_for_order(OrderId, Items) <-
    .print("[CUSTOMER] Paying for order ", OrderId);
    submit_payment(OrderId, Items)[artifact_id(B)];
    // payment_pending(true) is now on the board → n_customer_must_confirm activates
    // customer never confirms order details — n_customer_must_confirm will INACTIVATE
    // when bank removes payment_pending
    +pay_for_order("ORDER-001","book:3,pen:2");   // aim belief → n_customer_must_pay FULFILLED
    .print("[CUSTOMER] Payment submitted. n_customer_must_pay fulfilled.");
    .wait(500);
    .print("[CUSTOMER] Session complete — leaving store.");
    -registered_customer.   // → n_customer_may_browse PERMISSION INACTIVATED
-!pay_for_order(OrderId, Items) <-
    .print("[CUSTOMER] Payment failed for ", OrderId).

// Receive shipment status update from manager
+shipment_status(Status) <-
    .print("[CUSTOMER] Shipment update: ", Status).

{ include("$jacamoJar/templates/common-cartago.asl") }
{ include("$jacamoJar/templates/common-moise.asl") }
