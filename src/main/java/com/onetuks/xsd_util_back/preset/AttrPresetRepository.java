package com.onetuks.xsd_util_back.preset;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttrPresetRepository extends JpaRepository<AttrPresetEntity, Long> {

  List<AttrPresetEntity> findAllByOrderBySortOrderAscIdAsc();
}
