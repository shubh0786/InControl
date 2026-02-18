package com.incontrol.service;

import com.incontrol.model.ActivityLog;
import com.incontrol.model.Organization;
import com.incontrol.model.User;
import com.incontrol.repository.ActivityLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivityLogService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    public void log(String action, String details, User user, Organization org) {
        ActivityLog log = new ActivityLog(action, details, user, org);
        activityLogRepository.save(log);
    }

    public void log(String action, String details, String entityType, Long entityId, User user, Organization org) {
        ActivityLog log = new ActivityLog(action, details, user, org);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        activityLogRepository.save(log);
    }

    public List<ActivityLog> getRecentActivity(Long orgId) {
        return activityLogRepository.findTop20ByOrganizationIdOrderByCreatedAtDesc(orgId);
    }
}
