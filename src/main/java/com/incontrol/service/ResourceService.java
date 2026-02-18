package com.incontrol.service;

import com.incontrol.model.Resource;
import com.incontrol.repository.ResourceDocRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ResourceService {

    private final ResourceDocRepository resourceDocRepository;

    @Autowired
    public ResourceService(ResourceDocRepository resourceDocRepository) {
        this.resourceDocRepository = resourceDocRepository;
    }

    public Optional<Resource> findById(Long id) {
        return resourceDocRepository.findById(id);
    }

    public List<Resource> findBySite(Long siteId) {
        return resourceDocRepository.findBySiteId(siteId);
    }

    public List<Resource> findBySiteAndCategory(Long siteId, String category) {
        return resourceDocRepository.findBySiteIdAndCategory(siteId, category);
    }

    public Resource save(Resource resource) {
        return resourceDocRepository.save(resource);
    }

    public void delete(Long id) {
        resourceDocRepository.deleteById(id);
    }
}
