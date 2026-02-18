package com.incontrol.service;

import com.incontrol.model.Organization;
import com.incontrol.model.Role;
import com.incontrol.model.Site;
import com.incontrol.model.User;
import com.incontrol.repository.OrganizationRepository;
import com.incontrol.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.security.Principal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private OrganizationRepository organizationRepository;

    public User registerUser(String email, String password, String firstName, String lastName, String orgName, String industry) {
        Organization org = new Organization(orgName, industry);
        org = organizationRepository.save(org);

        User user = new User(email, passwordEncoder.encode(password), firstName, lastName, Role.ADMIN);
        user.setOrganization(org);
        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public List<User> findByOrganization(Long orgId) {
        return userRepository.findByOrganizationId(orgId);
    }

    public User saveUser(User user) {
        return userRepository.save(user);
    }

    public void updatePin(Long userId, String pin) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setPin(pin);
            userRepository.save(user);
        });
    }

    public User getCurrentUser(Principal principal) {
        if (principal == null) {
            return null;
        }
        return userRepository.findByEmail(principal.getName())
                .orElse(null);
    }

    public User createStaffUser(String email, String password, String firstName, String lastName, Role role, Organization org, Site site) {
        User user = new User(email, passwordEncoder.encode(password), firstName, lastName, role);
        user.setOrganization(org);
        user.setSite(site);
        return userRepository.save(user);
    }
}
