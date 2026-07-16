package com.sportbike.marketplace.shipping;

import com.sportbike.marketplace.enums.DeliveryMethod;

public interface ShippingService {
    ShippingQuote quote(String destinationCity, DeliveryMethod method);
}
