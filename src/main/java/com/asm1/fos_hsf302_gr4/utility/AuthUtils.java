package com.asm1.fos_hsf302_gr4.utility;

public class AuthUtils {
    public static String encoding(String pText, int key) {
        if (pText == null) return null;
        String alphabet = "abcdefghijklmnopqrstuvwxyz";
        pText = pText.toLowerCase();
        StringBuilder cText = new StringBuilder();

        for (int i = 0; i < pText.length(); i++) {
            char currentChar = pText.charAt(i);
            int charIndex = alphabet.indexOf(currentChar);

            if (charIndex != -1) { // Chỉ mã hóa nếu là chữ cái a-z
                int newIndex = (charIndex + key) % 26;
                cText.append(alphabet.charAt(newIndex));
            } else {
                cText.append(currentChar); // Giữ nguyên số (123...) và ký tự đặc biệt
            }
        }
        return cText.toString();
    }
    public static String decoding(String cText, int key) {

        String alphabet = "abcdefghijklmnopqrstuvwxyz";
        cText = cText.toLowerCase();
        String pText = "";

        for (int i = 0; i < cText.length(); i++) {

            int charIndex = alphabet.indexOf(cText.charAt(i));
            int newIndex = (charIndex - key) % 26;

            if (newIndex < 0) {
                newIndex = alphabet.length() + newIndex;
            }

            char plainChar = alphabet.charAt(newIndex);
            pText = pText + plainChar;
        }

        return pText;
    }
}