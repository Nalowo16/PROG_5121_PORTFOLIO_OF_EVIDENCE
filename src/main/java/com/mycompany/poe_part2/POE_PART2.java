/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.poe_part2;

import javax.swing.*;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class POE_PART2 {
    private static boolean exit = false;
    private static int Total_messages = 0;
    private static int messageCounter = 0;
    static final JSONArray messageStorage = new JSONArray();
    private static final java.util.List<JSONObject> sentMessages = new ArrayList<>();

    public static void main(String[] args) {
        while (!exit) {
            int choice = showVerticalMenu();
            switch (choice) {
                case 0 -> sendMessage();
                case 1 -> showRecentlySentMessages();
                case 2 -> displaySenderAndRecipients();
                case 3 -> displayLongestMessage();
                case 4 -> searchMessageID();
                case 5 -> searchRecipient();
                case 6 -> deleteUsingHash();
                case 7 -> reportFullDetails();
                case 8 -> exit = true;
                default -> JOptionPane.showMessageDialog(null, "Invalid option.");
            }

            JOptionPane.showMessageDialog(null, "Total Messages sent: " + Total_messages);
            saveMessagesToJSON();
        }
    }

    // ==== Custom Vertical Menu ====
    private static int showVerticalMenu() {
        String[] options = {
                "Send Message",
                "Recently Sent Messages",
                "Display Sender and Recipient",
                "Display Longest Message",
                "Search Message ID",
                "Search Messages by Recipient",
                "Delete Message by Hash",
                "Display Full Report",
                "Quit"
        };

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel("Select an Option:"));
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        ButtonGroup group = new ButtonGroup();
        JRadioButton[] buttons = new JRadioButton[options.length];

        for (int i = 0; i < options.length; i++) {
            buttons[i] = new JRadioButton(options[i]);
            group.add(buttons[i]);
            panel.add(buttons[i]);
        }

        int result = JOptionPane.showConfirmDialog(null, panel, "UCHAT Menu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            for (int i = 0; i < buttons.length; i++) {
                if (buttons[i].isSelected()) return i;
            }
        }
        return -1;
    }

    // ==== Send Message ====
    static void sendMessage() {
        long messageId = 10000000000L + new Random().nextInt(900000000);
        messageCounter++;

        String recipient = JOptionPane.showInputDialog("Enter recipient number (+CCXXXXXXXXXX):");
        recipient = checkRecipient(recipient);
        if (recipient == null) return;

        String message = JOptionPane.showInputDialog("Type your message (max 250 chars):");
        if (message == null || message.length() > 250) {
            JOptionPane.showMessageDialog(null, "Message must be less than 250 characters.");
            return;
        }

        String[] words = message.trim().split("\\s+");
        String hash = String.format("%02d:%d:%s%s",
                Long.valueOf(Long.toString(messageId).substring(0, 2)),
                messageCounter,
                words[0].toUpperCase(),
                words.length > 1 ? words[words.length - 1].toUpperCase() : "");

        String[] actions = {"Send", "Disregard", "Store"};
        int action = JOptionPane.showOptionDialog(null,
                "Choose what to do with this message:",
                "Message Options",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, actions, actions[0]);

        if (action == 1) {
            JOptionPane.showMessageDialog(null, "Message disregarded.");
            return;
        }

        JSONObject JSONMessage = new JSONObject();
        JSONMessage.put("MessageID", messageId);
        JSONMessage.put("MessageHash", hash);
        JSONMessage.put("Recipient", recipient);
        JSONMessage.put("Message", message);

        if (action == 2) {
            messageStorage.add(JSONMessage);
            JOptionPane.showMessageDialog(null, "Message stored.");
            return;
        }

        sentMessages.add(JSONMessage);
        Total_messages++;

        JOptionPane.showMessageDialog(null,
                "Message Sent!\n" +
                        "Message ID: " + messageId + "\n" +
                        "Message Hash: " + hash + "\n" +
                        "Recipient: " + recipient + "\n" +
                        "Message: " + message);
    }

    // ==== Save Stored Messages ====
    static void saveMessagesToJSON() {
        try (FileWriter file = new FileWriter("storedMessages.json")) {
            file.write(messageStorage.toJSONString());
            file.flush();
            System.out.println("Stored messages saved to storedMessages.json");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ==== Validate Recipient ====
    private static String checkRecipient(String recipient) {
        if (recipient == null || !recipient.matches("\\+\\d{9,12}")) {
            JOptionPane.showMessageDialog(null, "Invalid number. Must include international code and be <=12 digits.");
            return null;
        }
        return recipient;
    }

    // ==== Recently Sent ====
    static void showRecentlySentMessages() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages have been sent yet.");
            return;
        }

        StringBuilder sb = new StringBuilder("Recently Sent Messages:\n");
        for (JSONObject msg : sentMessages) {
            sb.append("Recipient: ").append(msg.get("Recipient"))
                    .append("\nMessage: ").append(msg.get("Message"))
                    .append("\nHash: ").append(msg.get("MessageHash"))
                    .append("\n\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // ==== Display Recipients ====
    static void displaySenderAndRecipients() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages to display.");
            return;
        }

        StringBuilder sb = new StringBuilder("Recipients:\n");
        for (JSONObject msg : sentMessages) {
            sb.append("Recipient: ").append(msg.get("Recipient")).append("\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // ==== Display Longest Message ====
    static void displayLongestMessage() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages found.");
            return;
        }

        JSONObject longest = null;
        for (JSONObject msg : sentMessages) {
            if (longest == null || msg.get("Message").toString().length() > longest.get("Message").toString().length()) {
                longest = msg;
            }
        }

        JOptionPane.showMessageDialog(null,
                "Longest Message:\nRecipient: " + longest.get("Recipient") +
                        "\nMessage: " + longest.get("Message"));
    }

    // ==== Search by Recipient ====
    static void searchRecipient() {
        String input = JOptionPane.showInputDialog("Enter recipient number to search:");
        StringBuilder sb = new StringBuilder("Messages for " + input + ":\n");
        boolean found = false;

        for (JSONObject msg : sentMessages) {
            if (msg.get("Recipient").toString().equals(input)) {
                found = true;
                sb.append("ID: ").append(msg.get("MessageID"))
                        .append("\nMessage: ").append(msg.get("Message"))
                        .append("\n\n");
            }
        }
        JOptionPane.showMessageDialog(null, found ? sb.toString() : "No messages found for this recipient.");
    }

    // ==== Delete by Hash ====
    static void deleteUsingHash() {
        String input = JOptionPane.showInputDialog("Enter message hash to delete:");
        Iterator<JSONObject> iterator = sentMessages.iterator();
        while (iterator.hasNext()) {
            JSONObject msg = iterator.next();
            if (msg.get("MessageHash").equals(input)) {
                iterator.remove();
                Total_messages--;
                JOptionPane.showMessageDialog(null, "Message deleted.");
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "No message found with that hash.");
    }

    // ==== Full Report ====
    static void reportFullDetails() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No messages found.");
            return;
        }

        StringBuilder sb = new StringBuilder("Full Message Report:\n");
        for (JSONObject msg : sentMessages) {
            sb.append("ID: ").append(msg.get("MessageID"))
                    .append(", Hash: ").append(msg.get("MessageHash"))
                    .append(", Recipient: ").append(msg.get("Recipient"))
                    .append(", Message: ").append(msg.get("Message"))
                    .append("\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // ==== Search by Message ID ====
    static void searchMessageID() {
        String input = JOptionPane.showInputDialog("Enter message ID to search:");
        for (JSONObject msg : sentMessages) {
            if (msg.get("MessageID").toString().equals(input)) {
                JOptionPane.showMessageDialog(null,
                        "Found Message:\nRecipient: " + msg.get("Recipient") +
                                "\nMessage: " + msg.get("Message"));
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "No message found with that ID.");
    }


    static boolean validateLogin(String administrator, String string) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}

