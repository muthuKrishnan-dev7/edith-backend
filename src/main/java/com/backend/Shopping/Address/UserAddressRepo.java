package com.backend.Shopping.Address;

import com.backend.Store.Store.StoreEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAddressRepo extends JpaRepository<UserAddressEntity, Long> {
    List<UserAddressEntity> findByUserIdAndStoreId(Long userId, Long store);

    Optional<UserAddressEntity> findByIdAndUserId(Long aLong, Long userId);
}
