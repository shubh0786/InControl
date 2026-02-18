package com.incontrol.service;

import com.incontrol.model.Site;
import com.incontrol.repository.OrganizationRepository;
import com.incontrol.repository.SiteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SiteService {

    private final SiteRepository siteRepository;
    private final OrganizationRepository organizationRepository;

    @Autowired
    public SiteService(SiteRepository siteRepository, OrganizationRepository organizationRepository) {
        this.siteRepository = siteRepository;
        this.organizationRepository = organizationRepository;
    }

    public Optional<Site> findById(Long id) {
        return siteRepository.findById(id);
    }

    public List<Site> findByOrganization(Long orgId) {
        return siteRepository.findByOrganizationId(orgId);
    }

    public Site save(Site site) {
        return siteRepository.save(site);
    }

    public void delete(Long id) {
        siteRepository.deleteById(id);
    }
}
