package com.backend.Orders.OrderItems;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemsRepo extends JpaRepository<OrderItemsEntity, Long> {

//  ================================================== Seller Methods ==================================================

    List<OrderItemsEntity> findByOrderId(Long id);

    List<OrderItemsEntity> findByOrder_IdInOrderById(List<Long> orderIds);


//  ================================================== Seller Methods ==================================================

    List<OrderItemsEntity> findByStoreIdAndOrderIdIn(long storeId, List<Long> orderIds);


}
