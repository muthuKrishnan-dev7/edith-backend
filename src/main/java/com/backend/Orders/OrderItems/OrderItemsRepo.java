package com.backend.Orders.OrderItems;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemsRepo extends JpaRepository<OrderItemsEntity, Long> {

    List<OrderItemsEntity> findByOrderId(Long id);


//  ================================================== Seller Methods ==================================================

    List<OrderItemsEntity> findByStoreIdAndOrderIdIn(long storeId, List<Long> orderIds);


}
