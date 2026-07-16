package com.sportbike.marketplace.shipping;

import com.sportbike.marketplace.enums.DeliveryMethod;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class StandardShippingService implements ShippingService {
    @Override
    public ShippingQuote quote(String destinationCity, DeliveryMethod method) {
        BigDecimal fee = switch (method) {
            case PICKUP -> BigDecimal.ZERO;
            case STANDARD_SHIPPING -> new BigDecimal("150000");
            case EXPRESS_SHIPPING -> new BigDecimal("300000");
        };
        int days = method == DeliveryMethod.EXPRESS_SHIPPING ? 2 : method == DeliveryMethod.PICKUP ? 0 : 5;
        return new ShippingQuote(method, fee, LocalDate.now().plusDays(days));
    }
}
