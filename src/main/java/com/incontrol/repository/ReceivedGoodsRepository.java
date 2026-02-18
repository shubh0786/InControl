package com.incontrol.repository;

import com.incontrol.model.ReceivedGoods;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReceivedGoodsRepository extends JpaRepository<ReceivedGoods, Long> {

    List<ReceivedGoods> findBySiteIdOrderByRecordedAtDesc(Long siteId);
}
