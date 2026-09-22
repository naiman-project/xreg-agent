// To see the constituting norms, send .send(executor, tell, order(5))

/** Execute plans **/

!start.

+!start
    <-  +order(1);
        .wait(13000);
        .print("new order...");
        -+order(2).

+!executed(executor, NID, designed(modify, subject, X))
    <-  .print("EXECUTE PLAN");
        ?spec(regulative, NID, Cond, obligation(Subject, Maintenance, Object, Deadline));
        .print("specification of ", NID, ": ", spec(regulative, NID, Cond, obligation(Subject, Maintenance, Object, Deadline)));
        Cons = obligation(X, Maintenance, Object, Deadline);
        .print("Modifying the CONS to : ", Cons);
        .concat("norm ", NID, " : ", Cond, " -> ", Cons, " .", Norm);
        .print("Norm: ", Norm);
        for (.range(I, 1, 10)) { // this could be input for when
            .wait(1000);
            .print("execute in ", 10-I, " seconds");
        }
        adaptation.actions.modify_norm(NID, Cond, Cons);
        .print("EXECUTED ADAPTATION: ", Norm);
        +executed(ID, NID, designed(modify, subject, X)); //obligation fulfilled
        .

/** Normative facts **/

+spec(TY,ID,COND,CONS)
    <-  .print("specification: ", spec(TY,ID,COND,CONS));
        .

+active(obligation(alice, M, executed(ID, designed(OP, Norm)), D))
    <-  .print("active obligation: ", executed(ID, designed(OP, Norm)));
        !executed(ID, designed(OP, Norm));
        .

+active(obligation(Me, M, What, D)) : .my_name(Me)
    <-  .print(Me, " obliged to achieve: ", What);
        !What;
        .

+active(obligation(Ag, M, O, D))
    <-  .print(Ag, " obliged to achieve: ", O);
        .


+Instance[source(npli)]
    <-  .print("NPL FACT: ", Instance) .

+Constitutive[source(np)]
    <-  .print("SAI FACT: ", Constitutive) .

+active(O)
    <-  .print("active obligation: ", O);
        .

+fulfilled(O)
    <-  .print("fulfilled obligation: ", O).

+unfulfilled(O)
    <-  .print("unfulfilled obligation: ", O).


{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }