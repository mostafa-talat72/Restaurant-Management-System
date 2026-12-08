package com.restauranttablereservationapi.restaurantmanagementsystem.helper;

// Process variable names of orderRequestProcessId. Plain enum like RoleEnum:
// the constant name IS the variable name, so name() is what goes to the engine.
public enum OrderProcessVariable {
        // Decision variables read by the BPMN gateways: the value APPROVE takes
    // the approved flow, anything else falls to the gateway default (reject).
    autoOrderStatus,      // automaticCheckValidationTaskId -> checkIsValidGatewayId
    kitchenReviewStatus,  // kitchenReviewTaskId -> kitchenReviewDecisionGatewayId
    paymentStatus         // paymentOrderId -> checkPaymentGateway
}
