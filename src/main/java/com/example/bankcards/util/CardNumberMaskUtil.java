package com.example.bankcards.util;

public class CardNumberMaskUtil {

    public static String mask(String encryptedNumber) {
        if (encryptedNumber == null || encryptedNumber.length() < 4) {
            return "**** **** **** ????";
        }
        String lastFour = encryptedNumber.substring(encryptedNumber.length() - 4);
        return "**** **** **** " + lastFour;
    }
}
