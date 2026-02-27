package cn.wisteria.boot;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

class BootStarterApplicationTest {

    private static final Logger log = LoggerFactory.getLogger(BootStarterApplicationTest.class);

    @Test
    void testLogger() {
        log.info("Hello World");
    }

}
