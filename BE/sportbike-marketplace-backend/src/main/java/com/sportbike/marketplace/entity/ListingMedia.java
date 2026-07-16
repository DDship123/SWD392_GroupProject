package com.sportbike.marketplace.entity;

import com.sportbike.marketplace.enums.MediaType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "listing_media")
public class ListingMedia extends BaseUuidEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private BicycleListing listing;
    @Column(nullable = false, length = 1000)
    private String mediaUrl;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MediaType mediaType;
    @Column(nullable = false)
    private int displayOrder;
    @Column(nullable = false)
    private boolean thumbnail;
}
