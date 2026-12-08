package com.restauranttablereservationapi.restaurantmanagementsystem.helper;

// The order lifecycle codes stored in ORDER_STATUS.code. Plain enum like
// RoleEnum: the constant name IS the code, so name() is what the service
// sends to the DB and what the BPMN mirrors in ORDERS.order_status_id.
public enum OrderStatusCode {

    // Saved but the process has not started yet.
    CREATED,
    // Waiting on submitOrderTaskId (CUSTOMER).
    PENDING_SUBMIT,
    // Waiting on kitchenReviewTaskId (KITCHEN) after OrderValidationWorker approves.
    PENDING_KITCHEN_REVIEW,
    // Waiting on paymentOrderId (CASHIER) after the kitchen approves.
    PENDING_PAYMENT,
    // Waiting on orderExecutionTaskId (KITCHEN) after payment is approved.
    PREPARING,
    // Waiting on readyAndDeliveryTaskId (DELIVERY).
    OUT_FOR_DELIVERY,
    // Reached approvedEventId.
    COMPLETED,
    // Reached autoRejectEventId (worker returned a non-APPROVE result).
    REJECTED_AUTO,
    // Reached kitchenReviewRejectEventId.
    REJECTED_KITCHEN,
    // Reached paymentOrderRejectEventId.
    REJECTED_PAYMENT,
    // Manual cancellation through the API (no BPMN end event of its own).
    CANCELLED
}
