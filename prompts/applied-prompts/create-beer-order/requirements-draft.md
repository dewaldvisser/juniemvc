
# Implementing BeerOrder and BeerOrderLine Entities with JPA and Lombok

## Overview of Relationships
Based on the requirements, we need to implement the following relationships:
- A `BeerOrder` can have multiple `BeerOrderLine` items (one-to-many relationship)
- Each `BeerOrderLine` belongs to one `BeerOrder` (many-to-one relationship)
- Each `BeerOrderLine` references one `Beer` (many-to-one relationship)

## Step 1: Create the BeerOrder Entity

```java
package guru.springframework.juniemvc.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class BeerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Version
    private Integer version;

    private String customerRef;
    private BigDecimal paymentAmount;
    private String status;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdDate;

    @UpdateTimestamp
    private LocalDateTime updateDate;

    @OneToMany(mappedBy = "beerOrder", cascade = CascadeType.ALL)
    private Set<BeerOrderLine> beerOrderLines;
}
```

## Step 2: Create the BeerOrderLine Entity

```java
package guru.springframework.juniemvc.entities;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
public class BeerOrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Version
    private Integer version;

    @ManyToOne
    private BeerOrder beerOrder;

    @ManyToOne
    private Beer beer;

    private Integer orderQuantity;
    private Integer quantityAllocated;
    private String status;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdDate;

    @UpdateTimestamp
    private LocalDateTime updateDate;
}
```

## Step 3: Update the Beer Entity

If you want to navigate from Beer to BeerOrderLines, you can add this relationship to the Beer entity:

```java
@OneToMany(mappedBy = "beer")
private Set<BeerOrderLine> beerOrderLines;
```

## Implementation Notes

1. **Lombok Annotations**:
    - `@Getter` and `@Setter`: Generate getters and setters for all fields
    - `@NoArgsConstructor`: Generate a no-args constructor required by JPA
    - `@AllArgsConstructor`: Generate a constructor with all fields
    - `@Builder`: Enable the builder pattern for object creation

2. **JPA Annotations**:
    - `@Entity`: Mark the class as a JPA entity
    - `@Id`: Specify the primary key
    - `@GeneratedValue`: Configure auto-generation of IDs
    - `@Version`: Enable optimistic locking with a version field
    - `@OneToMany`: Define one-to-many relationship from BeerOrder to BeerOrderLine
    - `@ManyToOne`: Define many-to-one relationships from BeerOrderLine to BeerOrder and Beer
    - `@CreationTimestamp` and `@UpdateTimestamp`: Automatically manage creation and update timestamps
    - `@Column(updatable = false)`: Ensure createdDate is never updated after initial creation

3. **Relationship Configuration**:
    - The `mappedBy = "beerOrder"` in BeerOrder's `@OneToMany` annotation indicates that the BeerOrderLine entity owns the relationship through its beerOrder field
    - `CascadeType.ALL` ensures that operations on BeerOrder cascade to its BeerOrderLines (e.g., if you delete a BeerOrder, its BeerOrderLines are also deleted)

4. **Bidirectional Relationship Management**:
    - When adding a BeerOrderLine to a BeerOrder, make sure to set both sides of the relationship:
   ```java
   beerOrderLine.setBeerOrder(beerOrder);
   beerOrder.getBeerOrderLines().add(beerOrderLine);
   ```

5. **Initialization of Collections**:
    - Initialize the beerOrderLines collection in BeerOrder to avoid NullPointerException:
   ```java
   @Builder.Default
   @OneToMany(mappedBy = "beerOrder", cascade = CascadeType.ALL)
   private Set<BeerOrderLine> beerOrderLines = new HashSet<>();
   ```