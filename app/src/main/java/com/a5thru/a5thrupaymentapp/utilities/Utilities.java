package com.a5thru.a5thrupaymentapp.utilities;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Utilities {

    public static String byteArrayToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();

        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }

        return sb.toString();
    }

    public static byte[] hexToByteArray(String hexString) {
        int len = hexString.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hexString.charAt(i), 16) << 4)
                    | Character.digit(hexString.charAt(i + 1), 16));
        }
        return data;
    }

    public static boolean checkCardExpired(String expiryDate) {
        try {
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM/yy");
            simpleDateFormat.setLenient(false);
            Date expiry = simpleDateFormat.parse(expiryDate);
            boolean expired = expiry.before(new Date());
            return expired;
        }
        catch (Exception e) {
            return true;
        }
    }

    public static String generateNewID() {
        long date = System.currentTimeMillis();
        return new SimpleDateFormat("yyyyMMddHHmmssSSSS").format(date);
    }

}
