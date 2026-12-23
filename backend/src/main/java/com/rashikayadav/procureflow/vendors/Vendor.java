package com.rashikayadav.procureflow.vendors;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "vendors")
public class Vendor {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false, length = 160)
    private String name;
    @Column(name = "contact_name", length = 120)
    private String contactName;
    @Column(length = 320)
    private String email;
    @Column(length = 40)
    private String phone;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
    @Version
    private long version;

    protected Vendor() {}
    public Vendor(String name, String contactName, String email, String phone) {
        this.name = name; this.contactName = contactName; this.email = email; this.phone = phone;
    }
    @PrePersist void beforeInsert() { createdAt = updatedAt = Instant.now(); }
    @PreUpdate void beforeUpdate() { updatedAt = Instant.now(); }
    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getContactName() { return contactName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isActive() { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public long getVersion() { return version; }
    public void update(String name, String contactName, String email, String phone, Boolean active) {
        if (name != null) this.name = name;
        if (contactName != null) this.contactName = contactName;
        if (email != null) this.email = email;
        if (phone != null) this.phone = phone;
        if (active != null) this.active = active;
    }
}
