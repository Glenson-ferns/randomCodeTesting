// Utility helpers for hex parsing and binary conversion used by the demo.
public class HexUtils {

    // Quick heuristic: does this look like 1-2 char hex (0-9, A-F)?
    // Accepts null/empty safely and normalises input.
    public static boolean looksLikeHex(String s) {
        if (s == null) return false;
        s = s.trim().toUpperCase();
        if (s.length() < 1 || s.length() > 2) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean digit = (c >= '0' && c <= '9');
            boolean hexLetter = (c >= 'A' && c <= 'F');
            if (!digit && !hexLetter) return false;
        }
        return true;
    }

    // Manual hex -> decimal conversion using Horner's method.
    // Returns null for invalid input rather than throwing.
    public static Integer convertHexToDecimal(String hex) {
        try {
            if (hex == null) return null;
            hex = hex.trim().toUpperCase();
            if (hex.isEmpty()) return null;
            int result = 0;
            for (int i = 0; i < hex.length(); i++) {
                char c = hex.charAt(i);
                int digitValue;
                if (c >= '0' && c <= '9') digitValue = c - '0';
                else if (c >= 'A' && c <= 'F') digitValue = c - 'A' + 10;
                else return null; // unexpected char — bail out
                result = result * 16 + digitValue;
            }
            return result;
        } catch (Exception e) {
            System.out.println("  [debug][HexUtils] conversion exception: " + e.getMessage());
            return null;
        }
    }

    // Convert decimal to binary string without using built-in helpers.
    // Handles zero and negative inputs. Uses a long accumulator to avoid overflow
    // when negating Integer.MIN_VALUE.
    public static String toBinaryStringNoLib(int number) {
        if (number == 0) return "0";
        boolean negative = number < 0;
        long value = number;
        if (negative) value = -value; // safe because value is long

        StringBuilder reversed = new StringBuilder();
        while (value > 0) {
            reversed.append((char)('0' + (value % 2)));
            value = value / 2;
        }
        String result = reversed.reverse().toString();
        return negative ? ("-" + result) : result;
    }
}
