package com.incontrol.repository;

import com.incontrol.model.ProvingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProvingRecordRepository extends JpaRepository<ProvingRecord, Long> {

    List<ProvingRecord> findBySiteIdOrderByRecordedAtDesc(Long siteId);

    List<ProvingRecord> findBySiteIdAndMenuItemOrderByRecordedAtDesc(Long siteId, String menuItem);

    List<ProvingRecord> findBySiteIdAndMenuItemAndIsWeeklyCheck(Long siteId, String menuItem, boolean isWeeklyCheck);
}
