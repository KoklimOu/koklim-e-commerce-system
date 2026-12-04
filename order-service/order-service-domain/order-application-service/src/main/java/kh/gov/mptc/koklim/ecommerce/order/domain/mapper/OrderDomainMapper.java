package kh.gov.mptc.koklim.ecommerce.order.domain.mapper;

import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CommandOrderItem;
import kh.gov.mptc.koklim.ecommerce.order.domain.dto.CreateOrderCommand;
import kh.gov.mptc.koklim.ecommerce.order.domain.entity.Order;
import kh.gov.mptc.koklim.ecommerce.order.domain.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderDomainMapper {

    @Mapping(source = "customerId", target = "customerId.value")
    @Mapping(source = "businessId", target = "businessId.value")
    @Mapping(source = "price", target = "price.amount")
    Order createOrderCommandToOrder(CreateOrderCommand createOrderCommand);

    @Mapping(source = "productId", target = "product.id.value")
    @Mapping(source = "price", target = "price.amount")
    @Mapping(source = "subTotal", target = "subTotal.amount")
    OrderItem commandOrderItemToOrderItem(CommandOrderItem commandOrderItem);

}
