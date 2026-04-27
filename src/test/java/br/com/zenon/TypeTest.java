package br.com.zenon;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TypeTest {

    @Test
    void values() {
    }

    @Test
    void valueOf() {
        assertEquals(Type.PAYMENT, Type.valueOf("PAYMENT"));
    }
}