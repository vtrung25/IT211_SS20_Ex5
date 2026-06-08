package com.example.b5.client;

import com.example.b5.dto.QrRequest;
import com.example.b5.dto.QrResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "qrClient", url = "${mockapi.qr.url}")
public interface QrGeneratorClient {
    @PostMapping("/generate-qr")
    QrResponse generateQrCode(@RequestBody QrRequest request);
}