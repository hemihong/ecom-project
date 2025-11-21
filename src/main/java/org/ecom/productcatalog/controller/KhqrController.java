package org.ecom.productcatalog.controller;

import lombok.RequiredArgsConstructor;
import org.ecom.productcatalog.dto.KhqrRequest;
import org.ecom.productcatalog.dto.KhqrResponse;
import org.ecom.productcatalog.util.KhqrGenerator;
import org.ecom.productcatalog.util.QrCodeGenerator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class KhqrController {

    private final QrCodeGenerator qrCodeGenerator;

    @PostMapping("/khqr")
    public ResponseEntity<?> generateKhqr(@RequestBody KhqrRequest request) {

        // build payload
        String payload = KhqrGenerator.generatePayload(
                request.getMerchantName(),
                request.getMerchantCity(),
                request.getMerchantAccountId(),
                request.getAmount(),
                request.getCurrency(),
                request.getTxRef(),
                request.isDynamic()
        );

        // create PNG base64 (size 400x400)
        String base64 = qrCodeGenerator.generateQrBase64(payload, 400, 400);

        KhqrResponse resp = new KhqrResponse(payload, base64);
        return ResponseEntity.ok(resp);
    }
}
