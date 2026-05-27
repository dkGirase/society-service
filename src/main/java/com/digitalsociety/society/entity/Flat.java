package com.digitalsociety.society.entity;

import com.digitalsociety.society.enums.FlatType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(
        name = "flats",
        uniqueConstraints = @UniqueConstraint(
                name = "unique_society_flat",
                columnNames = {"society_id", "block_name", "flat_number"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Flat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "society_id", nullable = false)
    private Society society;

    @Column(name = "flat_number", nullable = false, length = 10)
    private String flatNumber;

    @Column(name = "block_name", length = 20)
    private String blockName;

    @Column(name = "floor_number")
    private Integer floorNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "flat_type", nullable = false)
    private FlatType flatType;

    @Column(name = "parking_slots")
    private Integer parkingSlots;

    @OneToMany(mappedBy = "flat", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Parking> parkingList;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}