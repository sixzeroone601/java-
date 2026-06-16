package com.example.learnspringbootvue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TestMethod {
    @Test
    void test() {
        Method me = new Method();
        assertEquals(3, me.add(1,2));
        assertEquals("A", me.getScoreLevel(90));
        assertEquals("B", me.getScoreLevel(80));
        assertEquals("C", me.getScoreLevel(70));
        assertEquals("D", me.getScoreLevel(60));
        assertEquals("E", me.getScoreLevel(59));
        assertEquals("E", me.getScoreLevel(0));
        // 断言一定会抛出IllegalArgumentException
        assertThrows(IllegalArgumentException.class,()->me.getScoreLevel(101));
        assertThrows(IllegalArgumentException.class,()->me.getScoreLevel(-1));
    }
}
