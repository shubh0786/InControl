package com.incontrol.repository;

import com.incontrol.model.DiaryNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiaryNoteRepository extends JpaRepository<DiaryNote, Long> {

    List<DiaryNote> findBySiteIdOrderByRecordedAtDesc(Long siteId);

    List<DiaryNote> findBySiteIdAndCategoryOrderByRecordedAtDesc(Long siteId, String category);

    List<DiaryNote> findBySiteIdAndImportantOrderByRecordedAtDesc(Long siteId, boolean important);
}
