package org.ecom.productcatalog.util;

import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class EmvQrUtil {

    private EmvQrUtil() {}

    /**
     * Build an EMV TLV element: tag (2 chars) + len (2 chars decimal) + value
     */
    public static String tlv(String tag, String value) {
        if (value == null) value = "";
        int len = value.getBytes(StandardCharsets.UTF_8).length;
        return String.format("%s%02d%s", tag, len, value);
    }

    /**
     * Build nested TLV: pass pre-built nested content as value
     */
    public static String nestedTlv(String tag, String nestedContent) {
        int len = nestedContent.getBytes(StandardCharsets.UTF_8).length;
        return String.format("%s%02d%s", tag, len, nestedContent);
    }

    /**
     * Compute CRC16/CCITT-FALSE (poly 0x1021, init 0xFFFF) for a string (ASCII bytes).
     * EMV QR requires uppercase hex (4 chars).
     */
    public static String computeCRC16(String input) {
        byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
        int crc = 0xFFFF;
        for (byte b : bytes) {
            crc ^= ((b & 0xFF) << 8);
            for (int i = 0; i < 8; i++) {
                if ((crc & 0x8000) != 0) {
                    crc = (crc << 1) ^ 0x1021;
                } else {
                    crc <<= 1;
                }
                crc &= 0xFFFF;
            }
        }
        return String.format("%04X", crc & 0xFFFF);
    }

    /**
     * Helper to map ISO currency code (e.g. "KHR","USD") to numeric currency code for EMV (e.g. 116,840).
     * Expand mapping as needed.
     */
    public static String currencyToNumeric(String currency) {
        if (currency == null) return "116"; // default KHR
        switch (currency.toUpperCase()) {
            case "USD": return "840";
            case "KHR": return "116";
            case "THB": return "764";
            case "EUR": return "978";
            default: return "116";
        }
    }
}
