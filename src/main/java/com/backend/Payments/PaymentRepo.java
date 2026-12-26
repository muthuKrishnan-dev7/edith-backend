package com.backend.Payments;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepo extends JpaRepository<PaymentEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PaymentEntity p join fetch p.order where p.store.id = :storeId and p.razorpayOrderId = :rzpOrderId")
    Optional<PaymentEntity> findForUpdate(@Param("storeId") Long storeId, @Param("rzpOrderId") String rzpOrderId);

    @Query("select p from PaymentEntity p join fetch p.order o join fetch o.user where p.store.id = :storeId and p.razorpayOrderId = :rzpOrderId")
    Optional<PaymentEntity> findByStoreIdAndRazorpayOrderId(@Param("storeId") Long storeId, @Param("rzpOrderId") String rzpOrderId);

    Optional<PaymentEntity> findByRazorpayOrderId(String razorpayOrderId);

    List<PaymentEntity> findByRazorpayOrderIdIn(List<String> razorpayOrderIds);

}
