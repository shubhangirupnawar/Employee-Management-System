package com.practice;

/**
 * Demonstrates String immutability, StringBuilder usage, and Palindrome checking.
 */
public final class StringPrograms {

    private StringPrograms() {
    }

    public static boolean isPalindrome(String input) {
        if (input == null) {
            return false;
        }
        String normalized = input.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        int left = 0;
        int right = normalized.length() - 1;
        while (left < right) {
            if (normalized.charAt(left) != normalized.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

    /**
     * Proves String immutability: concat returns a new String object while the original stays unchanged.
     */
    public static boolean demonstrateImmutability() {
        String original = "Java";
        String modified = original.concat(" 17");
        return "Java".equals(original) && "Java 17".equals(modified) && original != modified;
    }

    public static String reverseWithBuilder(String input) {
        if (input == null) {
            return null;
        }
        return new StringBuilder(input).reverse().toString();
    }
}
