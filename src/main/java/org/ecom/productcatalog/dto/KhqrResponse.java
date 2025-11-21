package org.ecom.productcatalog.dto;

public class KhqrResponse {
    private String payload;
    private String qrBase64; // PNG Base64 (no data URI prefix)

    public KhqrResponse() {}
    public KhqrResponse(String payload, String qrBase64) {
        this.payload = payload;
        this.qrBase64 = qrBase64;
    }

    public String getPayload() { return payload; }
    public void setPayload(String payload) { this.payload = payload; }
    public String getQrBase64() { return qrBase64; }
    public void setQrBase64(String qrBase64) { this.qrBase64 = qrBase64; }
}
