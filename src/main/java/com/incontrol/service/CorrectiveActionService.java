package com.incontrol.service;

import com.incontrol.model.CorrectiveAction;
import com.incontrol.repository.CorrectiveActionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CorrectiveActionService {

    private final CorrectiveActionRepository correctiveActionRepository;

    @Autowired
    public CorrectiveActionService(CorrectiveActionRepository correctiveActionRepository) {
        this.correctiveActionRepository = correctiveActionRepository;
    }

    public Optional<CorrectiveAction> findById(Long id) {
        return correctiveActionRepository.findById(id);
    }

    public List<CorrectiveAction> findBySite(Long siteId) {
        return correctiveActionRepository.findBySiteId(siteId);
    }

    public List<CorrectiveAction> findByAssignedTo(Long userId) {
        return correctiveActionRepository.findByAssignedToId(userId);
    }

    public List<CorrectiveAction> findByStatus(CorrectiveAction.Status status) {
        return correctiveActionRepository.findByStatus(status);
    }

    public CorrectiveAction save(CorrectiveAction action) {
        return correctiveActionRepository.save(action);
    }

    public CorrectiveAction resolve(Long id, String resolution) {
        CorrectiveAction action = correctiveActionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Corrective action not found: " + id));
        action.setStatus(CorrectiveAction.Status.RESOLVED);
        action.setResolution(resolution);
        action.setResolvedAt(LocalDateTime.now());
        return correctiveActionRepository.save(action);
    }

    public long countOpen() {
        return correctiveActionRepository.countByStatusIn(
                Arrays.asList(CorrectiveAction.Status.OPEN, CorrectiveAction.Status.IN_PROGRESS));
    }
}
