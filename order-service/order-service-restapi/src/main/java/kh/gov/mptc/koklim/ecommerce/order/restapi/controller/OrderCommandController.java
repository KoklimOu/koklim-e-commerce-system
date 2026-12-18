package kh.gov.mptc.koklim.ecommerce.order.restapi.controller;

import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CreateOrderCommand;
import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CreateOrderResult;
import kh.gov.mptc.koklim.ecommerce.order.domain.port.input.CreateOrderInputPort;
import kh.gov.mptc.koklim.ecommerce.order.domain.usecase.CreateOrderUseCase;
import kh.gov.mptc.koklim.ecommerce.order.restapi.dto.OrderCreateRequest;
import kh.gov.mptc.koklim.ecommerce.order.restapi.dto.OrderCreateResponse;
import kh.gov.mptc.koklim.ecommerce.order.restapi.mapper.OrderWebMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderCommandController {

    // Declare required dependency
    private final CreateOrderInputPort createOrderInputPort;
    private final OrderWebMapper orderWebMapper;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public OrderCreateResponse createOrder(
            @Valid @RequestBody OrderCreateRequest orderCreateRequest
    ) {
        // Mapping logic
        CreateOrderCommand createOrderCommand = orderWebMapper
                .orderCreateRequestToCreateOrderCommand(orderCreateRequest);

        // UseCase logic
        CreateOrderResult createOrderResult = createOrderInputPort.execute(createOrderCommand);

        // Mapping logic
        return orderWebMapper.createOrderResultToOrderCreateResponse(createOrderResult);
    }

}
