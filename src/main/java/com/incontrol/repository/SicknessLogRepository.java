package com.incontrol.repository;

import com.incontrol.model.SicknessLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SicknessLogRepository extends JpaRepository<SicknessLog, Long> {

    List<SicknessLog> findBySiteIdOrderByRecordedAtDesc(Long siteId);
}
