package com.incontrol.model;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sites")
public class Site {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String address;
    private String phone;
    private String type;
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @OneToMany(mappedBy = "site", cascade = CascadeType.ALL)
    private List<Equipment> equipment = new ArrayList<>();

    @OneToMany(mappedBy = "site", cascade = CascadeType.ALL)
    private List<Supplier> suppliers = new ArrayList<>();

    @OneToMany(mappedBy = "site", cascade = CascadeType.ALL)
    private List<ScheduledTask> scheduledTasks = new ArrayList<>();

    @OneToMany(mappedBy = "site", cascade = CascadeType.ALL)
    private List<FormTemplate> formTemplates = new ArrayList<>();

    @OneToMany(mappedBy = "site", cascade = CascadeType.ALL)
    private List<Resource> resources = new ArrayList<>();

    @OneToMany(mappedBy = "site", cascade = CascadeType.ALL)
    private List<User> users = new ArrayList<>();

    private LocalDateTime createdAt = LocalDateTime.now();

    public Site() {}

    public Site(String name, Organization organization) {
        this.name = name;
        this.organization = organization;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Organization getOrganization() { return organization; }
    public void setOrganization(Organization organization) { this.organization = organization; }
    public List<Equipment> getEquipment() { return equipment; }
    public void setEquipment(List<Equipment> equipment) { this.equipment = equipment; }
    public List<Supplier> getSuppliers() { return suppliers; }
    public void setSuppliers(List<Supplier> suppliers) { this.suppliers = suppliers; }
    public List<ScheduledTask> getScheduledTasks() { return scheduledTasks; }
    public void setScheduledTasks(List<ScheduledTask> scheduledTasks) { this.scheduledTasks = scheduledTasks; }
    public List<FormTemplate> getFormTemplates() { return formTemplates; }
    public void setFormTemplates(List<FormTemplate> formTemplates) { this.formTemplates = formTemplates; }
    public List<Resource> getResources() { return resources; }
    public void setResources(List<Resource> resources) { this.resources = resources; }
    public List<User> getUsers() { return users; }
    public void setUsers(List<User> users) { this.users = users; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Transient
    public int getEquipmentCount() {
        return equipment != null ? equipment.size() : 0;
    }

    @Transient
    public int getStaffCount() {
        return users != null ? users.size() : 0;
    }
}
