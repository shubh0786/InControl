package com.incontrol.service;

import com.incontrol.model.*;
import com.incontrol.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class FoodSafetyService {

    private final ProvingRecordRepository provingRecordRepository;
    private final CoolingLogRepository coolingLogRepository;
    private final ReceivedGoodsRepository receivedGoodsRepository;
    private final SicknessLogRepository sicknessLogRepository;
    private final CustomerComplaintRepository customerComplaintRepository;
    private final DiaryNoteRepository diaryNoteRepository;

    @Autowired
    public FoodSafetyService(ProvingRecordRepository provingRecordRepository,
                             CoolingLogRepository coolingLogRepository,
                             ReceivedGoodsRepository receivedGoodsRepository,
                             SicknessLogRepository sicknessLogRepository,
                             CustomerComplaintRepository customerComplaintRepository,
                             DiaryNoteRepository diaryNoteRepository) {
        this.provingRecordRepository = provingRecordRepository;
        this.coolingLogRepository = coolingLogRepository;
        this.receivedGoodsRepository = receivedGoodsRepository;
        this.sicknessLogRepository = sicknessLogRepository;
        this.customerComplaintRepository = customerComplaintRepository;
        this.diaryNoteRepository = diaryNoteRepository;
    }

    // ProvingRecord
    public ProvingRecord saveProvingRecord(ProvingRecord record) {
        return provingRecordRepository.save(record);
    }

    public Optional<ProvingRecord> findProvingRecordById(Long id) {
        return provingRecordRepository.findById(id);
    }

    public List<ProvingRecord> findProvingRecordsBySite(Long siteId) {
        return provingRecordRepository.findBySiteIdOrderByRecordedAtDesc(siteId);
    }

    public void deleteProvingRecord(Long id) {
        provingRecordRepository.deleteById(id);
    }

    public Map<String, Object> getProvingStatus(Long siteId, String menuItem) {
        List<ProvingRecord> allRecords = provingRecordRepository.findBySiteIdAndMenuItemOrderByRecordedAtDesc(siteId, menuItem);
        int provingCount = 0;
        LocalDateTime lastWeeklyCheck = null;

        for (ProvingRecord record : allRecords) {
            if (record.isWeeklyCheck()) {
                if (lastWeeklyCheck == null) {
                    lastWeeklyCheck = record.getRecordedAt();
                }
            } else {
                provingCount++;
            }
        }

        Map<String, Object> status = new HashMap<>();
        status.put("provingCount", provingCount);
        status.put("proven", provingCount >= 3);
        status.put("lastWeeklyCheck", lastWeeklyCheck);
        return status;
    }

    // CoolingLog
    public CoolingLog saveCoolingLog(CoolingLog log) {
        return coolingLogRepository.save(log);
    }

    public Optional<CoolingLog> findCoolingLogById(Long id) {
        return coolingLogRepository.findById(id);
    }

    public List<CoolingLog> findCoolingLogsBySite(Long siteId) {
        return coolingLogRepository.findBySiteIdOrderByRecordedAtDesc(siteId);
    }

    public void deleteCoolingLog(Long id) {
        coolingLogRepository.deleteById(id);
    }

    public boolean validateCooling(CoolingLog log) {
        if (log.getTempAfter2Hours() == null || log.getTempAfter4Hours() == null) {
            return false;
        }
        return log.getTempAfter2Hours() <= 21 && log.getTempAfter4Hours() <= 5;
    }

    // ReceivedGoods
    public ReceivedGoods saveReceivedGoods(ReceivedGoods goods) {
        return receivedGoodsRepository.save(goods);
    }

    public Optional<ReceivedGoods> findReceivedGoodsById(Long id) {
        return receivedGoodsRepository.findById(id);
    }

    public List<ReceivedGoods> findReceivedGoodsBySite(Long siteId) {
        return receivedGoodsRepository.findBySiteIdOrderByRecordedAtDesc(siteId);
    }

    public void deleteReceivedGoods(Long id) {
        receivedGoodsRepository.deleteById(id);
    }

    // SicknessLog
    public SicknessLog saveSicknessLog(SicknessLog log) {
        return sicknessLogRepository.save(log);
    }

    public Optional<SicknessLog> findSicknessLogById(Long id) {
        return sicknessLogRepository.findById(id);
    }

    public List<SicknessLog> findSicknessLogsBySite(Long siteId) {
        return sicknessLogRepository.findBySiteIdOrderByRecordedAtDesc(siteId);
    }

    public void deleteSicknessLog(Long id) {
        sicknessLogRepository.deleteById(id);
    }

    // CustomerComplaint
    public CustomerComplaint saveCustomerComplaint(CustomerComplaint complaint) {
        return customerComplaintRepository.save(complaint);
    }

    public Optional<CustomerComplaint> findCustomerComplaintById(Long id) {
        return customerComplaintRepository.findById(id);
    }

    public List<CustomerComplaint> findCustomerComplaintsBySite(Long siteId) {
        return customerComplaintRepository.findBySiteIdOrderByRecordedAtDesc(siteId);
    }

    public void deleteCustomerComplaint(Long id) {
        customerComplaintRepository.deleteById(id);
    }

    public List<CustomerComplaint> findUnresolvedComplaints(Long siteId) {
        return customerComplaintRepository.findBySiteIdAndResolved(siteId, false);
    }

    // DiaryNote
    public DiaryNote saveDiaryNote(DiaryNote note) {
        return diaryNoteRepository.save(note);
    }

    public Optional<DiaryNote> findDiaryNoteById(Long id) {
        return diaryNoteRepository.findById(id);
    }

    public List<DiaryNote> findDiaryNotesBySite(Long siteId) {
        return diaryNoteRepository.findBySiteIdOrderByRecordedAtDesc(siteId);
    }

    public List<DiaryNote> findDiaryNotesBySiteAndCategory(Long siteId, String category) {
        return diaryNoteRepository.findBySiteIdAndCategoryOrderByRecordedAtDesc(siteId, category);
    }

    public void deleteDiaryNote(Long id) {
        diaryNoteRepository.deleteById(id);
    }

    public List<DiaryNote> findImportantDiaryNotes(Long siteId) {
        return diaryNoteRepository.findBySiteIdAndImportantOrderByRecordedAtDesc(siteId, true);
    }
}
