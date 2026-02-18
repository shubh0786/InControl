package com.incontrol.repository;

import com.incontrol.model.CustomerComplaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerComplaintRepository extends JpaRepository<CustomerComplaint, Long> {

    List<CustomerComplaint> findBySiteIdOrderByRecordedAtDesc(Long siteId);

    List<CustomerComplaint> findBySiteIdAndResolved(Long siteId, boolean resolved);
}
