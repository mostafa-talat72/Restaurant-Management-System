package com.restauranttablereservationapi.restaurantmanagementsystem.service;

import java.util.Map;

public interface WorkFlowService {

    Long startProcess(Long orderId, Long userId, String orderRef);
    void completeTask(Long processInstanceKey, String taskId, Map<String, Object> variables);
    void cancelProcess(Long processInstanceKey);
}
