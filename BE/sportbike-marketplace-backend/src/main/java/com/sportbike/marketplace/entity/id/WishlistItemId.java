package com.sportbike.marketplace.entity.id;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class WishlistItemId implements Serializable {
    @Column(name = "wishlist_id")
    private UUID wishlistId;
    @Column(name = "listing_id")
    private UUID listingId;
}
