/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package com.mycompany.poe_part2;

import org.junit.*;
import static org.junit.Assert.*;
import org.json.simple.JSONObject;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import org.json.simple.JSONArray;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

public class POE_PART2Test {

    @Before
    public void setUp() {
        POE_PART2.messageStorage.clear();
    }

    @Test
    public void testValidateLoginSuccess() {
        assertTrue(POE_PART2.validateLogin("administrator", "5678"));
    }

    @Test
    public void testValidateLoginFailure() {
        assertFalse(POE_PART2.validateLogin("admin", "1234"));
    }

    @Test
    public void testCheckRecipientValid() {
        String valid = "+27831234567";
        assertEquals(valid, invokeCheckRecipient(valid));
    }

    @Test
    public void testCheckRecipientInvalid() {
        assertNull(invokeCheckRecipient("0831234567")); // Missing +
        assertNull(invokeCheckRecipient("+27831234567890")); // Too long
        assertNull(invokeCheckRecipient(null)); // Null input
    }

    @Test
    public void testSaveMessagesToJSON() throws IOException, ParseException {
        JSONObject msg = new JSONObject();
        msg.put("MessageID", "01:1:HELLOTHERE");
        msg.put("Recipient", "+27831234567");
        msg.put("Message", "Hello there!");
        POE_PART2.messageStorage.add(msg);

        POE_PART2.saveMessagesToJSON();

        File file = new File("storedMessages.json");
        assertTrue(file.exists());

        JSONParser parser = new JSONParser();
        JSONArray loaded = (JSONArray) parser.parse(new FileReader(file));
        assertEquals(1, loaded.size());

        JSONObject loadedMsg = (JSONObject) loaded.get(0);
        assertEquals("01:1:HELLOTHERE", loadedMsg.get("MessageID"));
        assertEquals("+27831234567", loadedMsg.get("Recipient"));
        assertEquals("Hello there!", loadedMsg.get("Message"));

        file.delete(); // Clean up
    }

    // Helper to invoke private CheckRecipient method via reflection
    private String invokeCheckRecipient(String input) {
        try {
            java.lang.reflect.Method method = POE_PART2.class.getDeclaredMethod("CheckRecipient", String.class);
            method.setAccessible(true);
            return (String) method.invoke(null, input);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
            return null;
        }
    }
}
