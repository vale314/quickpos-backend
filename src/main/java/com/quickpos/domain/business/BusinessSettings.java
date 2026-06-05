package com.quickpos.domain.business;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "business_settings")
public class BusinessSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false, unique = true)
    private Business business;

    @Column(nullable = false, length = 10)
    private String language = "en";

    @Column(name = "ticket_footer_text")
    private String ticketFooterText;

    @Column(name = "show_powered_by_quickpos", nullable = false)
    private Boolean showPoweredByQuickpos = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public BusinessSettings() {
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Business getBusiness() { return business; }
    public void setBusiness(Business business) { this.business = business; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getTicketFooterText() { return ticketFooterText; }
    public void setTicketFooterText(String ticketFooterText) { this.ticketFooterText = ticketFooterText; }

    public Boolean getShowPoweredByQuickpos() { return showPoweredByQuickpos; }
    public void setShowPoweredByQuickpos(Boolean showPoweredByQuickpos) { this.showPoweredByQuickpos = showPoweredByQuickpos; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}