package com.tallervs.serviceorder;

import com.tallervs.customer.CustomerResponse;
import com.tallervs.technical.TechnicalResponse;
import com.tallervs.vehicle.VehicleResponse;

import java.time.LocalDateTime;

public record ServiceOrderResponse(
        Long id,
        LocalDateTime date,
        VehicleResponse vehicle,
        CustomerResponse customer,
        TechnicalResponse technical,
        String diagnosis,
        OrderStatus status
) {

    public static ServiceOrderResponse from(ServiceOrder order) {
        return new ServiceOrderResponse(
                order.getId(),
                order.getDate(),
                VehicleResponse.from(order.getVehicle()),
                CustomerResponse.from(order.getCustomer()),
                TechnicalResponse.from(order.getTechnical()),
                order.getDiagnosis(),
                order.getStatus());
    }
}
