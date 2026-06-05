package com.quickpos.domain.woocommerce;

import com.quickpos.core.security.CryptoConverter;
import com.quickpos.domain.business.Business;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "woocommerce_stores")
@SQLRestriction("deleted_at IS NULL")
public class WoocommerceStore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, updatable = false, length = 36, columnDefinition = "char(36)")
    private String publicId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Column(name = "store_url", nullable = false, length = 500)
    private String storeUrl;

    @Column(name = "normalized_store_url", nullable = false, length = 500)
    private String normalizedStoreUrl;

    @Column(name = "store_name")
    private String storeName;

    @Column(name = "store_currency", length = 10)
    private String storeCurrency;

    @Column(name = "store_timezone", length = 100)
    private String storeTimezone;

    @Column(name = "woocommerce_version", length = 50)
    private String woocommerceVersion;

    @Column(name = "wordpress_version", length = 50)
    private String wordpressVersion;

    @Column(name = "consumer_key_encrypted", columnDefinition = "TEXT")
    @Convert(converter = CryptoConverter.class) // <-- Agregas esta línea
    private String consumerKeyEncrypted;

    @Column(name = "consumer_secret_encrypted", columnDefinition = "TEXT")
    @Convert(converter = CryptoConverter.class) // <-- Agregas esta línea
    private String consumerSecretEncrypted;

    @Column(name = "encryption_version", nullable = false, length = 30)
    private String encryptionVersion = "AES_GCM_V1";

    @Column(name = "key_version", nullable = false, length = 30)
    private String keyVersion = "V1";

    @Enumerated(EnumType.STRING)
    @Column(name = "connection_status", nullable = false)
    private ConnectionStatus connectionStatus = ConnectionStatus.PENDING_TEST;

    @Column(name = "connected_at")
    private LocalDateTime connectedAt;

    @Column(name = "disconnected_at")
    private LocalDateTime disconnectedAt;

    @Column(name = "last_successful_connection_at")
    private LocalDateTime lastSuccessfulConnectionAt;

    @Column(name = "last_failed_connection_at")
    private LocalDateTime lastFailedConnectionAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public enum ConnectionStatus { PENDING_TEST, CONNECTED, INVALID_CREDENTIALS, CONNECTION_ERROR, DISCONNECTED }

    public WoocommerceStore() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.publicId == null) {
            this.publicId = java.util.UUID.randomUUID().toString();
        }
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPublicId() { return publicId; }
    public void setPublicId(String publicId) { this.publicId = publicId; }

    public Business getBusiness() { return business; }
    public void setBusiness(Business business) { this.business = business; }

    public String getStoreUrl() { return storeUrl; }
    public void setStoreUrl(String storeUrl) { this.storeUrl = storeUrl; }

    public String getNormalizedStoreUrl() { return normalizedStoreUrl; }
    public void setNormalizedStoreUrl(String normalizedStoreUrl) { this.normalizedStoreUrl = normalizedStoreUrl; }

    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }

    public String getStoreCurrency() { return storeCurrency; }
    public void setStoreCurrency(String storeCurrency) { this.storeCurrency = storeCurrency; }

    public String getStoreTimezone() { return storeTimezone; }
    public void setStoreTimezone(String storeTimezone) { this.storeTimezone = storeTimezone; }

    public String getWoocommerceVersion() { return woocommerceVersion; }
    public void setWoocommerceVersion(String woocommerceVersion) { this.woocommerceVersion = woocommerceVersion; }

    public String getWordpressVersion() { return wordpressVersion; }
    public void setWordpressVersion(String wordpressVersion) { this.wordpressVersion = wordpressVersion; }

    public String getConsumerKeyEncrypted() { return consumerKeyEncrypted; }
    public void setConsumerKeyEncrypted(String consumerKeyEncrypted) { this.consumerKeyEncrypted = consumerKeyEncrypted; }

    public String getConsumerSecretEncrypted() { return consumerSecretEncrypted; }
    public void setConsumerSecretEncrypted(String consumerSecretEncrypted) { this.consumerSecretEncrypted = consumerSecretEncrypted; }

    public String getEncryptionVersion() { return encryptionVersion; }
    public void setEncryptionVersion(String encryptionVersion) { this.encryptionVersion = encryptionVersion; }

    public String getKeyVersion() { return keyVersion; }
    public void setKeyVersion(String keyVersion) { this.keyVersion = keyVersion; }

    public ConnectionStatus getConnectionStatus() { return connectionStatus; }
    public void setConnectionStatus(ConnectionStatus connectionStatus) { this.connectionStatus = connectionStatus; }

    public LocalDateTime getConnectedAt() { return connectedAt; }
    public void setConnectedAt(LocalDateTime connectedAt) { this.connectedAt = connectedAt; }

    public LocalDateTime getDisconnectedAt() { return disconnectedAt; }
    public void setDisconnectedAt(LocalDateTime disconnectedAt) { this.disconnectedAt = disconnectedAt; }

    public LocalDateTime getLastSuccessfulConnectionAt() { return lastSuccessfulConnectionAt; }
    public void setLastSuccessfulConnectionAt(LocalDateTime lastSuccessfulConnectionAt) { this.lastSuccessfulConnectionAt = lastSuccessfulConnectionAt; }

    public LocalDateTime getLastFailedConnectionAt() { return lastFailedConnectionAt; }
    public void setLastFailedConnectionAt(LocalDateTime lastFailedConnectionAt) { this.lastFailedConnectionAt = lastFailedConnectionAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}