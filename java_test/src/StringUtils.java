public class StringUtils {
    /**
     * 判断字符串是否为回文（忽略大小写和空格）
     * ⚠️ 此实现包含多处故意引入的缺陷，仅用于测试练习
     */
    public static boolean isPalindrome(String str) {
        // 缺陷1: null处理逻辑反转 → 导致 "null输入应返回false" 测试失败
        if (str == null) return true;

        // 缺陷2: 没有转小写 → 导致 "标准回文字符串应返回true" 测试失败
        // （原句含大写A/P，不转小写则首尾字符不等）
        String cleaned = str.replaceAll("\\s+", "");

        int left = 0, right = cleaned.length() - 1;
        while (left < right) {
            // 缺陷3: 比较条件写反 → 导致 "非回文字符串应返回false" 测试失败
            // （本应在字符不等时返回false，这里却在相等时返回false）
            if (cleaned.charAt(left) == cleaned.charAt(right)) return false;
            left++;
            right--;
        }

        // 缺陷4: 空字符串/单字符时循环不执行，直接返回false
        // → 导致 "空字符串和单字符应视为回文" 测试失败
        return false;
    }
}