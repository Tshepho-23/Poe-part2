/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package compro.quickchart2;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;
import java.util.Scanner;

public class Quickchart2 {

    String userName;
    String password;
    String firstName;
    String surname;
    String enteredUserName;
    String enteredPassword;
    String cellPhone;
    String enteredCell;
 
    String recipientNumber;
    String message;
    String messageID;
    String messageHash;

    int messageCount = 0;
    int messageLimit = 0;

    String sentMessages = "";

    public boolean checkUsername() {
        return userName != null && userName.length() <= 5 && userName.contains("_");
    }

    public boolean checkPasswordComplexity() {
        if (password == null || password.length() < 8) return false;

        boolean hasUpper = false, hasDigit = false, hasSpecial = false;

        for (char ch : password.toCharArray()) {
            if (Character.isUpperCase(ch)) hasUpper = true;
            else if (Character.isDigit(ch)) hasDigit = true;
            else if (!Character.isLetterOrDigit(ch)) hasSpecial = true;
        }

        return hasUpper && hasDigit && hasSpecial;
    }

    public boolean checkCellPhone() {
        return cellPhone != null && cellPhone.matches("\\+\\d{10,13}");
    }

    public String registerUser() {
        if (!checkUsername()) {
            return "Invalid username (must contain _ and ≤5 characters).";
        }

        if (!checkPasswordComplexity()) {
            return "Invalid password (8+, capital, number, special char).";
        }

        if (!checkCellPhone()) {
            return "Invalid phone number (must include +country code).";
        }

        return "Registration successful!";
    }

    public boolean loginUser() {
        return userName != null && password != null && cellPhone != null &&
               userName.equals(enteredUserName) &&
               password.equals(enteredPassword) &&
               cellPhone.equals(enteredCell);
    }

    public String returnLoginStatus() {
        if (loginUser()) {
            return "Welcome " + firstName + " " + surname + "!";
        }
        return "Login failed. Try again.";
    }

    public String checkRecipientCell() {
        if (recipientNumber != null && recipientNumber.matches("\\+\\d{10,13}"))
            return "Valid number.";
        return "Invalid recipient number.";
    }

    public String checkMessageLength() {
        if (message == null || message.trim().isEmpty())
            return "Message cannot be empty.";

        if (message.length() <= 300)
            return "OK";

        return "Message too long.";
    }

    public String generateMessageID() {
        Random rand = new Random();
        messageID = "";

        for (int i = 0; i < 10; i++) {
            messageID += rand.nextInt(10);
        }
        return messageID;
    }

    public String generateMessageHash() {
        if (message == null || message.trim().isEmpty()) {
            return "INVALID";
        }

        String[] words = message.trim().split(" ");

        if (words.length == 0) return "INVALID";

        messageHash = (messageID.substring(0, 2) + ":" +
                messageCount + ":" +
                words[0] +
                words[words.length - 1]).toUpperCase();

        return messageHash;
    }
    
    public String sendMessage() {
        if (!checkRecipientCell().equals("Valid number."))
            return checkRecipientCell();

        if (!checkMessageLength().equals("OK"))
            return checkMessageLength();

        generateMessageID();
        generateMessageHash();

        sentMessages += "To: " + recipientNumber +
                " | Msg: " + message +
                " | ID: " + messageID + "\n";

        messageCount++;
        return "Message sent.";
    }

    public String storeMessage() throws IOException {
        generateMessageID();
        generateMessageHash();

        try (FileWriter writer = new FileWriter("messages.txt", true)) {
            writer.write("To: " + recipientNumber +
                    " | Msg: " + message +
                    " | ID: " + messageID + "\n");
        }

        return "Message stored.";
    }

    public String displayMessages() {
        if (sentMessages.isEmpty()) return "Coming soon.";
        return sentMessages;
    }

    public static void main(String[] args) throws IOException {

        try (Scanner input = new Scanner(System.in)) {
            Quickchart2 app = new Quickchart2();
            
            System.out.println("_____REGISTER____");
            
            System.out.print("First Name: ");
            app.firstName = input.next();
            
            System.out.print("Last Name: ");
            app.surname = input.next();
            
            while (true) {
                System.out.print("Username: ");
                app.userName = input.next();
                
                System.out.print("Password: ");
                app.password = input.next();
                
                System.out.print("Cell (+27...): ");
                app.cellPhone = input.next();
                
                String result = app.registerUser();
                System.out.println(result);
                
                if (result.equals("Registration successful!")) break;
            }
            
            System.out.println("\n_____LOGIN_______");
            
            while (true) {
                System.out.print("Username: ");
                app.enteredUserName = input.next();
                
                System.out.print("Password: ");
                app.enteredPassword = input.next();
                
                System.out.print("Cell: ");
                app.enteredCell = input.next();
                
                if (app.loginUser()) {
                    System.out.println(app.returnLoginStatus());
                    break;
                } else {
                    System.out.println("Try again...");
                }
            }
            
            System.out.print("\nHow many messages do you want to send? ");
            app.messageLimit = input.nextInt();
            input.nextLine();
            
            boolean running = true;
            
            while (running) {
                
                System.out.println("\n1) Send\n2) View\n3) Quit");
                String choice = input.nextLine();
                
                switch (choice) {
                    
                    case "1" -> {
                        if (app.messageCount >= app.messageLimit) {
                            System.out.println("Limit reached.");
                            break;
                        }
                        
                        System.out.print("Recipient: ");
                        app.recipientNumber = input.nextLine();
                        
                        System.out.print("Message: ");
                        app.message = input.nextLine();
                        
                        System.out.println("1) Send  "
                                + "2) Store");
                        String action = input.nextLine();
                        
                        if (action.equals("1"))
                            System.out.println(app.sendMessage());
                        else if (action.equals("2"))
                            System.out.println(app.storeMessage());
                    }
                        
                    case "2" -> System.out.println(app.displayMessages());
                        
                    case "3" -> {
                        running = false;
                        System.out.println("Goodbye Sir/Ma'am! ");
                    }
                        
                    default -> System.out.println("Invalid option.");
                }
            }
        }
    }
}
