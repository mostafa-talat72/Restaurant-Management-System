package com.restauranttablereservationapi.restaurantmanagementsystem.helper;

// Every element id of orderRequestProcessId, named exactly as it appears in
// bpmn/orderRequest.bpmn so name() can be sent to the engine. Plain enum like
// RoleEnum: no fields, the constant name is the id.
public enum OrderProcessElementId {

    // The deployed process itself.
    orderRequestProcessId,
    // Where the instance starts.
    startOrderEventId,
    // User tasks: someone has to complete them.
    submitOrderTaskId,
    // Service task: executed by the OrderValidationWorker job worker.
    automaticCheckValidationTaskId,
    // Gateway after the automatic validation.
    checkIsValidGatewayId,
    kitchenReviewTaskId,
    kitchenReviewDecisionGatewayId,
    paymentOrderId,
    checkPaymentGateway,
    orderExecutionTaskId,
    readyAndDeliveryTaskId,
    // End events: the instance stops here.
    approvedEventId,
    autoRejectEventId,
    kitchenReviewRejectEventId,
    paymentOrderRejectEventId,
    // Sequence flows: the connections between the elements above.
    startToSubmitPathId,
    submitToAutoCheckPathId,
    autoCheckToCheckGatewayPathId,
    checkValidToAutoRejectPathId,
    checkValidToKitchenReviewPathId,
    kitchenReviewToKitchenReviewDecisionGatewayPathId,
    kitchenReviewDecisionToPaymentOrderPathId,
    kitchenReviewDecisionToRejectPathId,
    paymentToCheckPaymentGatewayPathId,
    checkPaymentToRejectPathId,
    checkPaymentToOrderExecutionPathId,
    orderExecutionToReadyAndDeliveryPathId,
    customerDeliveredToApprovePathId
}
