package org.ecom.productcatalog.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Locale;
import java.util.Map;

public class KhqrGenerator {

    /**
     * Generate an EMV-style payload for KHQR-like QR code.
     *
     * NOTE: Replace GUI and sub-tags to match your bank requirements.
     *
     * @param merchantName visible merchant name
     * @param merchantCity merchant city
     * @param merchantAccountId merchant account identifier (merchant ID in Bakong)
     * @param amount numeric amount or null for open amount
     * @param currency ISO code like "KHR","USD"
     * @param txRef merchant transaction reference
     * @param dynamic true => dynamic QR (one-time), false => static QR
     */
    public static String generatePayload(String merchantName,
                                         String merchantCity,
                                         String merchantAccountId,
                                         BigDecimal amount,
                                         String currency,
                                         String txRef,
                                         boolean dynamic) {

        // 00 Payload Format indicator (01)
        String pfi = EmvQrUtil.tlv("00", "01");

        // 01 Point of Initiation - 12 = dynamic, 11 = static
        String poi = EmvQrUtil.tlv("01", dynamic ? "12" : "11");

        // Merchant account info (example). Many implementations put GUI and merchant id inside tag "29" or "26" etc.
        // For KHQR/Bakong you should set GUI per bank. Here we use a generic GUI placeholder "KH.BAKONG".
        String gui = EmvQrUtil.tlv("00", "KH.BAKONG"); // subtag 00 = GUI
        String acct = EmvQrUtil.tlv("01", merchantAccountId == null ? "" : merchantAccountId); // subtag 01 = merchant id
        String merchantInfoNested = gui + acct;
        // tag 26 is commonly used for Merchant Account Information (can vary)
        String merchantAccountInfo = EmvQrUtil.nestedTlv("26", merchantInfoNested);

        // Merchant Category Code (MCC) - 0000 if unknown
        String mcc = EmvQrUtil.tlv("52", "0000");

        // Currency numeric
        String currencyNumeric = EmvQrUtil.tlv("53", EmvQrUtil.currencyToNumeric(currency));

        // Amount (optional)
        String amt = "";
        if (amount != null) {
            // format without grouping, two decimal places
            DecimalFormat df = new DecimalFormat("0.00");
            df.setDecimalSeparatorAlwaysShown(true);
            df.setMaximumFractionDigits(2);
            df.setMinimumFractionDigits(2);
            String amtStr = df.format(amount);
            // In some EMV payloads amount uses dot . as decimal separator regardless of locale
            amtStr = amtStr.replace(',', '.');
            amt = EmvQrUtil.tlv("54", amtStr);
        }

        // Country code
        String country = EmvQrUtil.tlv("58", "KH");

        // Merchant name and city (59,60)
        String name = EmvQrUtil.tlv("59", merchantName == null ? "" : merchantName);
        String city = EmvQrUtil.tlv("60", merchantCity == null ? "" : merchantCity);

        // Additional data field template (62) e.g. transaction reference subtag 01
        String txRefTlv = EmvQrUtil.tlv("01", txRef == null ? "" : txRef);
        String additionalData = EmvQrUtil.nestedTlv("62", txRefTlv);

        // Build payload without CRC
        String payloadWithoutCrc = pfi + poi + merchantAccountInfo + mcc + currencyNumeric + amt + country + name + city + additionalData;

        // Append CRC placeholder (tag 63, length 04) per EMV before computing CRC
        String crcInput = payloadWithoutCrc + "6304";
        String crc = EmvQrUtil.computeCRC16(crcInput);

        // Final payload
        String payload = crcInput + crc;
        return payload;
    }
}
