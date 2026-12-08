package com.restauranttablereservationapi.restaurantmanagementsystem.config;

import io.camunda.client.annotation.Deployment;
import org.springframework.context.annotation.Configuration;

@Configuration
@Deployment(resources = "classpath:bpmn/orderRequest.bpmn")
public class OrderProcessDeployment {
}
