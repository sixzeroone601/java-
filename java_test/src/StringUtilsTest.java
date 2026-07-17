import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

class StringUtilsTest {

    @Test
    @DisplayName("标准回文字符串应返回true")
    void shouldReturnTrueForValidPalindrome() {
        assertTrue(StringUtils.isPalindrome("A man a plan a canal Panama"));
    }

    @Test
    @DisplayName("非回文字符串应返回false")
    void shouldReturnFalseForNonPalindrome() {
        assertFalse(StringUtils.isPalindrome("hello world"));
    }

    @Test
    @DisplayName("null输入应返回false而非抛出异常")
    void shouldReturnFalseForNullInput() {
        assertFalse(StringUtils.isPalindrome(null));
    }

    @Test
    @DisplayName("空字符串和单字符应视为回文")
    void shouldHandleEdgeCases() {
        assertAll("边界情况",
                () -> assertTrue(StringUtils.isPalindrome("")),
                () -> assertTrue(StringUtils.isPalindrome("a"))
        );
    }
}