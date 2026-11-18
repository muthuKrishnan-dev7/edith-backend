package com.backend.Store.StoreBusiness;

import com.backend.Store.Store.StoreEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "store_business_details")
public class StoreBusinessEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id")
    private StoreEntity store;

    @Column(name = "gst_number", length = 15)
    private String gstNumber;
    @Column(name = "pan_number", length = 10)
    private String panNumber;
    private String legalName;

}
