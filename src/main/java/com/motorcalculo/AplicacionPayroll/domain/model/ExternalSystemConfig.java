package com.motorcalculo.AplicacionPayroll.domain.model;

import com.motorcalculo.AplicacionPayroll.common.crypto.EncryptedStringConverter;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(
    name = "external_system_configs",
    uniqueConstraints = {
        @UniqueConstraint(name = "uq_system_config", columnNames = {"system_id", "config_key"})
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExternalSystemConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "system_id", nullable = false, foreignKey = @ForeignKey(name = "fk_sys_config_system"))
    private ExternalSystem system;

    @Column(name = "config_key", nullable = false, length = 100)
    private String configKey;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(name = "config_value", nullable = false, columnDefinition = "TEXT")
    private String configValue;

    @Builder.Default
    @Column(name = "is_secret", nullable = false)
    private Boolean isSecret = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.isSecret == null) {
            this.isSecret = false;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ExternalSystemConfig that = (ExternalSystemConfig) o;
        return Objects.equals(configKey, that.configKey) &&
               Objects.equals(system != null ? system.getId() : null, that.system != null ? that.system.getId() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(configKey, system != null ? system.getId() : null);
    }
}
