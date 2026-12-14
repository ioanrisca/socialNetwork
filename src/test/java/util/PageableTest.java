package util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageableTest {

    @Test
    void offsetUsesLongArithmetic() {
        Pageable pageable = new Pageable(Integer.MAX_VALUE, Integer.MAX_VALUE);

        assertEquals((long) Integer.MAX_VALUE * Integer.MAX_VALUE, pageable.getOffset());
    }
}
