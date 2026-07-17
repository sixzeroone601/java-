import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalculatorTest {
    private final Calculator calculator = new Calculator();

    @Test
    void shouldDivideCorrectly() {
        assertEquals(2.5, calculator.divide(5, 2), 0.001);
    }

    @Test
    void shouldThrowExceptionWhenDivideByZero() {
        // 验证异常类型 + 异常消息
        ArithmeticException ex = assertThrows(
                ArithmeticException.class,
                () -> calculator.divide(10, 0)
        );
        assertEquals("除数不能为零", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionOnIntegerOverflow() {
        assertThrows(ArithmeticException.class,
                () -> calculator.safeAdd(Integer.MAX_VALUE, 1)
        );
    }

    @Test
    void shouldHandleNegativeNumbers() {
        assertEquals(-3, calculator.safeAdd(-1, -2));
    }
}