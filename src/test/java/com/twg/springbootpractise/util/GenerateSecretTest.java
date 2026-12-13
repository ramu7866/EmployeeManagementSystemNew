
package com.twg.springbootpractise.util;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Base64;

import org.junit.jupiter.api.Test;

class GenerateSecretTest {

    @Test
    void testMainGeneratesValidSecret() {

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output));

            GenerateSecret.main(new String[]{});

            String secret = output.toString().trim();

            assertFalse(secret.isEmpty());

            byte[] decoded = Base64.getDecoder().decode(secret);

            assertEquals(32, decoded.length);

        } finally {
            System.setOut(originalOut);
        }
    }
}
