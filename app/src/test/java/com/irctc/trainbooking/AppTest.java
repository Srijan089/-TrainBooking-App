package com.irctc.trainbooking;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AppTest {

    @Test
    void appClassLoads() {
        App app = new App();
        assertNotNull(app);
    }
}
