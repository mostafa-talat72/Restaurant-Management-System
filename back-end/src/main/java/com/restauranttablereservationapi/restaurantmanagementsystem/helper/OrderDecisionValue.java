package com.restauranttablereservationapi.restaurantmanagementsystem.helper;

// The values the BPMN gateways compare against. The conditions are
// =autoOrderStatus = "APPROVE", =kitchenReviewStatus = "APPROVE" and
// =paymentStatus = "APPROVE"; the reject flow is the gateway default.
public enum OrderDecisionValue {
    APPROVE,
    REJECT
}
