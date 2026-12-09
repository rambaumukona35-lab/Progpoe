package com.mycompany.mukonast10519658part1;

import java.util.List;
import java.util.Scanner;

/**
 * Main entry point for QuickChat application.
 */
public class MukonaPoe {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Login userAccount = new Login();

        System.out.println("=== Registration ===");
        System.out.print("Enter username: ");
        String regUsername = scanner.nextLine();

        System.out.print("Enter password: ");
        String regPassword = scanner.nextLine();

        System.out.print("Enter cell phone number (+27...): ");
        String regCell = scanner.nextLine();

        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine();

        System.out.print("Enter last name: ");
        String lastName = scanner.nextLine();

        String registrationStatus = userAccount.registerUser(
                regUsername, regPassword, regCell, firstName, lastName
        );
        System.out.println(registrationStatus);

        if (!registrationStatus.contains("Cell phone number successfully added.")) {
            scanner.close();
            return;
        }

        System.out.println("\n=== Login ===");
        System.out.print("Enter username: ");
        String loginUsername = scanner.nextLine();

        System.out.print("Enter password: ");
        String loginPassword = scanner.nextLine();

        boolean isLoggedIn = userAccount.loginUser(loginUsername, loginPassword);
        System.out.println(userAccount.returnLoginStatus(isLoggedIn));

        if (!isLoggedIn) {
            scanner.close();
            return;
        }

        System.out.println("\nWelcome to QuickChat.");
        int messageCounter = 0;
        boolean running = true;

        while (running) {
            System.out.println("\n=== QuickChat Main Menu ===");
            System.out.println("1. Send Messages");
            System.out.println("2. Show Stored Messages");
            System.out.println("3. Reports & Search");
            System.out.println("4. Quit");
            System.out.print("Choose an option: ");

            int mainChoice = Integer.parseInt(scanner.nextLine().trim());

            switch (mainChoice) {
                case 1 -> {
                    System.out.print("How many messages would you like to enter? ");
                    int count = Integer.parseInt(scanner.nextLine().trim());

                    for (int i = 1; i <= count; i++) {
                        messageCounter++;
                        System.out.println("\n--- Message " + i + " ---");
                        System.out.print("Enter recipient number (+27...): ");
                        String recipient = scanner.nextLine();

                        System.out.print("Enter message (max 250 characters): ");
                        String text = scanner.nextLine();

                        Message msg = new Message(messageCounter, recipient, text);

                        System.out.println("Recipient valid: " + msg.checkRecipientCell());
                        System.out.println(msg.validateMessageLength());

                        System.out.println("Choose action: 1 = Send Message, 2 = Store Message, 3 = Disregard Message");
                        System.out.print("Enter choice: ");
                        int choice = Integer.parseInt(scanner.nextLine().trim());

                        System.out.println(msg.handleMessageAction(choice));
                        System.out.println(msg.printMessageDetails());
                    }
                }
                case 2 -> System.out.println(Message.displayStoredMessages());
                case 3 -> openReportsMenu(scanner);
                case 4 -> running = false;
                default -> System.out.println("Invalid option.");
            }
        }

        System.out.println("Total messages sent: " + Message.returnTotalMessages());
        scanner.close();
    }

    private static void openReportsMenu(Scanner scanner) {
        boolean runningMenu = true;
        while (runningMenu) {
            System.out.println("\n=== QuickChat Reports & Search ===");
            System.out.println("1. Display sent recipients & messages");
            System.out.println("2. Display longest message (sent & stored)");
            System.out.println("3. Search message by ID");
            System.out.println("4. Search messages by recipient");
            System.out.println("5. Delete message by hash");
            System.out.println("6. Display full messages report");
            System.out.println("7. Back to Main Menu");
            System.out.print("Choose an option: ");

            int option = Integer.parseInt(scanner.nextLine().trim());
            switch (option) {
                case 1 -> System.out.println(Message.displaySentRecipients());
                case 2 -> System.out.println("Longest message: " + Message.findLongestSentMessage());
                case 3 -> {
                    System.out.print("Enter Message ID: ");
                    String id = scanner.nextLine().trim();
                    Message found = Message.searchByMessageId(id);
                    System.out.println(found != null ? found.printMessageDetails() : "Message ID not found.");
                }
                case 4 -> {
                    System.out.print("Enter recipient number (+27...): ");
                    String rec = scanner.nextLine().trim();
                    List<Message> matches = Message.searchByRecipient(rec);
                    if (matches.isEmpty()) {
                        System.out.println("No messages found for recipient.");
                    } else {
                        for (Message m : matches) {
                            System.out.println(m.printMessageDetails());
                        }
                    }
                }
                case 5 -> {
                    System.out.println(Message.displayStoredMessages());
                    System.out.print("Enter Message Hash to delete: ");
                    String hash = scanner.nextLine().trim();
                    System.out.println(Message.deleteByMessageHash(hash));
                }
                case 6 -> System.out.println(Message.displaySentReport());
                case 7 -> runningMenu = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }
}
