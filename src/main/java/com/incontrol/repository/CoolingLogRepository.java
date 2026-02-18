package com.incontrol.repository;

import com.incontrol.model.CoolingLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CoolingLogRepository extends JpaRepository<CoolingLog, Long> {

    List<CoolingLog> findBySiteIdOrderByRecordedAtDesc(Long siteId);
}
