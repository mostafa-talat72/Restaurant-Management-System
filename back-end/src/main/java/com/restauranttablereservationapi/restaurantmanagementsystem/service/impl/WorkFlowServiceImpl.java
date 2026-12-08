package com.restauranttablereservationapi.restaurantmanagementsystem.service.impl;

import com.restauranttablereservationapi.restaurantmanagementsystem.exception.BadRequestException;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.MessageResolver;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.OrderProcessElementId;
import com.restauranttablereservationapi.restaurantmanagementsystem.helper.OrderProcessVariable;
import com.restauranttablereservationapi.restaurantmanagementsystem.service.WorkFlowService;
import io.camunda.client.CamundaClient;
import io.camunda.client.api.search.enums.UserTaskState;
import io.camunda.client.api.search.response.UserTask;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class WorkFlowServiceImpl implements WorkFlowService {


    private final CamundaClient camundaClient;
    private final MessageResolver messageResolver;

    @Override
    public Long startProcess(Long orderId, Long userId, String orderRef) {
        return camundaClient.newCreateInstanceCommand()
                .bpmnProcessId(OrderProcessElementId.orderRequestProcessId.name())
                .latestVersion()
                .startBeforeElement(OrderProcessElementId.automaticCheckValidationTaskId.name())
                .businessId(orderRef)
                .variables(Map.of(
                        "orderId", orderId,
                        "userId", userId,
                        "orderRef", orderRef
                ))
                .send()
                .join()
                .getProcessInstanceKey();
    }

    @Override
    public void completeTask(Long processInstanceKey, String elementId, Map<String, Object> variables) {
        UserTask userTask = findOpenTask(processInstanceKey, elementId);
        camundaClient.newCompleteUserTaskCommand(userTask.getUserTaskKey())
                .variables(Objects.isNull(variables)? Map.<String, Object>of(): variables)
                .send().join();
    }

    @Override
    public void cancelProcess(Long processInstanceKey) {
        camundaClient.newCancelInstanceCommand(processInstanceKey)
                .send().join();
    }

    private UserTask findOpenTask(Long processInstanceKey, String elementId){
        return camundaClient.newUserTaskSearchRequest()
                .filter( f -> f.processInstanceKey(processInstanceKey)
                        .elementId(elementId)
                        .state(UserTaskState.CREATED))
                .send()
                .join()
                .items()
                .stream()
                .findFirst()
                .orElseThrow(() -> new BadRequestException(
                        messageResolver.resolve("workflow.task.not.found",
                                elementId, processInstanceKey)
                ));
    }
}
