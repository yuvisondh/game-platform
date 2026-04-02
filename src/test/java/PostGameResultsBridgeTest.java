package ca.ucalgary.seng300.*;

import javafx.scene.web.WebEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class PostGameResultsBridgeTest {

    private WebEngine engine;
    private PostGameResultsBridge bridge;

    @BeforeEach
    void setUp() {
        engine = mock(WebEngine.class);
        bridge = new PostGameResultsBridge(engine);
    }

    @Test
    void rematch_shouldPrintStubMessage() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(output));

        try {
            bridge.rematch();
            assertTrue(output.toString().contains("Rematch requested - stub"));
        } finally {
            System.setOut(originalOut);
        }
    }

    @Test
    void log_shouldPrintMessageWithJsPrefix() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(output));

        try {
            bridge.log("hello from js");
            assertTrue(output.toString().contains("[JS]: hello from js"));
        } finally {
            System.setOut(originalOut);
        }
    }
}