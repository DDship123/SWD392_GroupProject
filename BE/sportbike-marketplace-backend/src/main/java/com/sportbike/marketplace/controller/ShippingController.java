package com.sportbike.marketplace.controller;

import com.sportbike.marketplace.enums.DeliveryMethod;
import com.sportbike.marketplace.shipping.ShippingQuote;
import com.sportbike.marketplace.shipping.ShippingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shipping")
@RequiredArgsConstructor
public class ShippingController {
    private final ShippingService shippingService;

    @GetMapping("/quote")
    public ShippingQuote quote(@RequestParam String destinationCity,
                               @RequestParam DeliveryMethod method) {
        return shippingService.quote(destinationCity, method);
    }
}
