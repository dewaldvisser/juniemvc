package guru.springframework.juniemvc.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a customer
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Version
    private Integer version;

    @Column(nullable = false)
    private String name;

    private String email;

    private String phoneNumber;

    @Column(nullable = false)
    private String addressLine1;

    private String addressLine2;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String postalCode;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdDate;

    @UpdateTimestamp
    private LocalDateTime updateDate;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    private Set<BeerOrder> beerOrders = new HashSet<>();

    /**
     * Convenience method to add a beer order
     * @param beerOrder the beer order to add
     */
    public void addBeerOrder(BeerOrder beerOrder) {
        beerOrders.add(beerOrder);
        beerOrder.setCustomer(this);
    }

    /**
     * Convenience method to remove a beer order
     * @param beerOrder the beer order to remove
     */
    public void removeBeerOrder(BeerOrder beerOrder) {
        beerOrders.remove(beerOrder);
        beerOrder.setCustomer(null);
    }
}