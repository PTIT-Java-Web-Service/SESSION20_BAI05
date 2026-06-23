package com.re.ss19.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "qr-generator-service", url = "https://mockapi.io/api/v1")
public interface QrGeneratorClient {

    @PostMapping("/qr")
    String generateQr(@RequestParam("orderId") Long orderId,
                      @RequestParam("fanEmail") String fanEmail);
}
