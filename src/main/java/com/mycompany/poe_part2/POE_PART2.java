/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.poe_part2;

import javax.swing.JOptionPane;
import java.util.*;
import java.io.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

/**
 *
 * @author RC_Student_Lab
 */
public class POE_PART2 {
    private static boolean exit;
    private static int Total_messages = 0;
    private static int Message_count;
    private static int messageCounter = 0;
    static final JSONArray messageStorage = new JSONArray();
    
    public static void main(String[] args) {
        
        while (!exit) {
          String[] Options = {"send message","Recently Sent Messages","Quit"};
          int Choice = JOptionPane.showOptionDialog(null, "Pick option:", "UCHAT Menu",
                  JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, Options,Options[0]);
          
          switch (Choice){
              case 0: sendMessage();
              break;
              case 1: showRecentlySentMessages();
              break;
              case 2: //Quit
                  exit = true;
                  break;
              default: JOptionPane.showMessageDialog(null,"Invalid Option.");
              break;
          }
          JOptionPane.showMessageDialog(null, "Total Messages sent: " + Total_messages);
           saveMessagesToJSON();
        }
        
    }
            
          static boolean login(String administrator, String password){
              String User_name = JOptionPane.showInputDialog("Enter Username:");
              String pass_word = JOptionPane.showInputDialog("Enter password:");
              
              if ("administrator".equals(User_name) && "5678".equals(password)){
                  return true;
              }else {
                  JOptionPane.showMessageDialog(null, "login error");
                  return false;
              }
          }
          static void sendMessage() {
              long messageId = 10000000000L + new Random ().nextInt(900000000);
              messageCounter++;
              
              String recipient = JOptionPane.showInputDialog("Punch-in recipient number (+CCXXXXXXXXXX) :");
              recipient = CheckRecipient(recipient);
              if (recipient == null) return; //if
              
              String message = JOptionPane.showInputDialog("Type-in your message (max 250 chars) :");
              if (message == null || message.length()>250) {
                  JOptionPane.showMessageDialog(null,"Type your message, must be less than 250 characters");
                  return;
              }
              String [] words = message.trim() .split("\\s+");
              String hash = String.format("%02d:%d:%s%s", 
                      Long.valueOf(Long.toString(messageId).substring(0, 2)),
                      messageCounter,
                      words[0].toUpperCase(),
                      words.length > 1 ? words[words.length - 1].toUpperCase():"");
              
              String[] actions = {"send", "disregard", "store"};
              
              int action = JOptionPane.showOptionDialog(null, 
                      "decide what to do with this message:",
                      "Message Options",
                      Total_messages , Message_count,null,actions,actions[0]);
              
              if (action == 1) {
                  JOptionPane.showMessageDialog(null,"Message disregarded.");
                  return;
              }
              JSONObject JSONMessage = new JSONObject();
              JSONMessage.put("MessageID", hash);
              JSONMessage.put("Recipient", recipient);
              JSONMessage.put("Message", message);
              
              if (action == 2) {
               messageStorage.add(JSONMessage);
                      JOptionPane.showMessageDialog(null, "Message stored.");
                  return;
              }
             Total_messages++;
              
              JOptionPane.showMessageDialog(null,
                      """
                      Message Sent!
                      Message ID: """ + messageId + "\n"+
                              "Message Hash: " + hash + "\n"+
                              "Recipient:" + recipient + "\n"+
                              "Message: " + message);
          }                        
         static void saveMessagesToJSON() {
             try (FileWriter file = new FileWriter("storedMessages.json")) {
                 file.write(messageStorage.toJSONString());
                 file.flush();
                  System.out.println("Stored messages saved to storedMessages.json");
             }catch (IOException e) {
                 e.printStackTrace();
             }
         }
            private static String CheckRecipient(String recipient) {
                if (recipient == null || !recipient.matches("\\+\\d{9,12}")) {
                    JOptionPane.showMessageDialog(null, "Invalid number. Must include international code and be <=12 digits.");
                    return null;
                }
                return recipient;
            }
            public static boolean validateLogin(String username, String password) {
    return "administrator".equals(username) && "5678".equals(password);
}

              static void showRecentlySentMessages() {
                      JOptionPane.showMessageDialog(null,"coming soon");
                   
              }

    
          
          
          
}   
    

