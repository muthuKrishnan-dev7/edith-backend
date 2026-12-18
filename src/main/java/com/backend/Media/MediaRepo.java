package com.backend.Media;

import com.backend.Media.Enums.MediaPlacement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MediaRepo extends JpaRepository<MediaEntity, Long> {

    Optional<MediaEntity> findByStoreIdAndPlacementAndSortOrder(
            Long storeId, MediaPlacement placement, Integer sortOrder);

    List<MediaEntity> findByStoreIdAndPlacementOrderBySortOrder(Long storeId, MediaPlacement placement);

    List<MediaEntity> findByStoreIdAndActiveTrueOrderByPlacementAscSortOrderAsc(Long storeId);

}
