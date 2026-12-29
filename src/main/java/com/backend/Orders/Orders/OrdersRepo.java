package com.backend.Orders.Orders;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrdersRepo extends JpaRepository<OrdersEntity, Long> {

//  ================================================== Seller Methods ==================================================

    List<OrdersEntity> findTop21ByStoreIdOrderByIdDesc(long storeId);
    List<OrdersEntity> findTop21ByStoreIdAndIdLessThanOrderByIdDesc(long storeId, long id);

    Optional<OrdersEntity> findByIdAndStoreId(Long orderId, long storeId);


//  ================================================== Customer Methods for Create order ==================================================

    Optional<OrdersEntity> findByStoreIdAndIdempotencyKey(Long storeId, String key);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("update OrdersEntity o set o.razorpayOrderId = :rzp where o.id = :id and o.razorpayOrderId is null")
    int setRazorpayOrderIdIfAbsent(@Param("id") Long id, @Param("rzp") String rzp);


//  ================================================== Customer Methods for track order ==================================================

    List<OrdersEntity> findByStore_IdAndUser_IdOrderByCreatedAtDesc(Long storeId, Long userId);
    Optional<OrdersEntity> findByIdAndStore_IdAndUser_Id(Long id, Long storeId, Long userId);

}
