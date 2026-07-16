package com.sportbike.marketplace.shipping;

import com.sportbike.marketplace.enums.DeliveryMethod;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ShippingQuote(DeliveryMethod method, BigDecimal fee, LocalDate estimatedDeliveryDate) {
}
