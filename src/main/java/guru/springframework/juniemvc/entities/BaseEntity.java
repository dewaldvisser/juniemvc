package guru.springframework.juniemvc.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Base entity class containing common fields for all entities.
 * This abstract class provides common fields like id, version, and timestamp fields
 * that are shared across all entities in the application.
 * 
 * @author Spring Framework Guru
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@MappedSuperclass
public abstract class BaseEntity {

    /**
     * Primary key for the entity
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * Version field for optimistic locking
     */
    @Version
    private Integer version;

    /**
     * Timestamp when the entity was created
     */
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdDate;

    /**
     * Timestamp when the entity was last updated
     */
    @UpdateTimestamp
    private LocalDateTime updatedDate;
}
