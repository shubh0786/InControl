package com.incontrol.repository;

import com.incontrol.model.Resource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceDocRepository extends JpaRepository<Resource, Long> {

    List<Resource> findBySiteId(Long siteId);
    List<Resource> findBySiteIdAndCategory(Long siteId, String category);
}
