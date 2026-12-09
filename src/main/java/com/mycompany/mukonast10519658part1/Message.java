package com.mycompany.mukonast10519658part1;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Handles QuickChat message creation, validation, parallel arrays, search, deletion, and reporting.
 */
public class Message {

    private static int totalSentMessages = 0;

    private static final List<Message> sentMessages = new ArrayList<>();
    private static final List<Message> storedMessages = new ArrayList<>();
    private static final List<Message> disregardedMessages = new ArrayList<>();
    private static final List<String> messageHashes = new ArrayList<>();
    private static final List<String> messageIds = new ArrayList<>();

    private final String messageId;
    private final int messageNumber;
    private final String recipientCell;
    private final String content;
    private final String messageHash;
    private String status;

    public Message(int messageNumber, String recipientCell, String content) {
        this.messageId = generateMessageId();
        this.messageNumber = messageNumber;
        this.recipientCell = recipientCell;
        this.content = content;
        this.messageHash = createMessageHash();
        this.status = "Created";
    }

    private String generateMessageId() {
        Random random = new Random();
        long number = 1_000_000_000L + (long) (random.nextDouble() * 9_000_000_000L);
        return String.valueOf(number);
    }

    public boolean checkMessageId() {
        return messageId != null && messageId.length() <= 10;
    }

    public boolean checkRecipientCell() {
        return recipientCell != null && recipientCell.matches("^\\+27[0-9]{7,9}$");
    }

    public String validateMessageLength() {
        if (content == null || content.length() > 250) {
            int excess = (content == null) ? 0 : content.length() - 250;
            return "Message exceeds 250 characters by " + excess + ", please reduce size.";
        }
        return "Message ready to send.";
    }

    public String createMessageHash() {
        String prefix = (messageId != null && messageId.length() >= 2)
                ? messageId.substring(0, 2)
                : "00";

        String cleanText = (content == null) ? "" : content.trim().replaceAll("[^a-zA-Z0-9 ]", "");
        String[] words = cleanText.isEmpty() ? new String[0] : cleanText.split("\\s+");

        String firstWord = words.length > 0 ? words[0] : "MSG";
        String lastWord = words.length > 1 ? words[words.length - 1] : firstWord;

        return (prefix + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    public String handleMessageAction(int choice) {
        if (!messageIds.contains(this.messageId)) {
            messageIds.add(this.messageId);
        }
        if (!messageHashes.contains(this.messageHash)) {
            messageHashes.add(this.messageHash);
        }

        return switch (choice) {
            case 1 -> {
                this.status = "Sent";
                totalSentMessages++;
                sentMessages.add(this);
                yield "Message successfully sent.";
            }
            case 2 -> {
                this.status = "Stored";
                storedMessages.add(this);
                yield "Message successfully stored.";
            }
            case 3 -> {
                this.status = "Disregarded";
                disregardedMessages.add(this);
                yield "Press 0 to delete message.";
            }
            default -> "Invalid option selected.";
        };
    }

    public String printMessageDetails() {
        return "Message ID: " + messageId + "\n"
                + "Message Hash: " + messageHash + "\n"
                + "Recipient: " + recipientCell + "\n"
                + "Message: " + content + "\n"
                + "Status: " + status;
    }

    public static String displayStoredMessages() {
        if (storedMessages.isEmpty()) {
            return "No stored messages available.";
        }
        StringBuilder sb = new StringBuilder("=== Stored Messages ===\n");
        for (Message m : storedMessages) {
            sb.append("Hash: ").append(m.getMessageHash())
              .append(" | ID: ").append(m.getMessageId())
              .append(" | Recipient: ").append(m.getRecipientCell())
              .append(" | Message: ").append(m.getContent()).append("\n");
        }
        return sb.toString().trim();
    }

    public static String displaySentRecipients() {
        if (sentMessages.isEmpty()) {
            return "No sent messages available.";
        }
        StringBuilder sb = new StringBuilder();
        for (Message m : sentMessages) {
            sb.append("Recipient: ").append(m.getRecipientCell())
              .append(" | Message: ").append(m.getContent()).append("\n");
        }
        return sb.toString().trim();
    }

    public static String findLongestSentMessage() {
        List<Message> allActive = new ArrayList<>();
        allActive.addAll(sentMessages);
        allActive.addAll(storedMessages);

        if (allActive.isEmpty()) {
            return "No messages available.";
        }
        Message longest = allActive.get(0);
        for (Message m : allActive) {
            if (m.getContent().length() > longest.getContent().length()) {
                longest = m;
            }
        }
        return longest.getContent();
    }

    public static Message searchByMessageId(String id) {
        if (id == null) {
            return null;
        }
        for (Message m : sentMessages) {
            if (m.getMessageId().equals(id)) {
                return m;
            }
        }
        for (Message m : storedMessages) {
            if (m.getMessageId().equals(id)) {
                return m;
            }
        }
        return null;
    }

    public static List<Message> searchByRecipient(String recipient) {
        List<Message> matches = new ArrayList<>();
        if (recipient == null) {
            return matches;
        }
        for (Message m : sentMessages) {
            if (m.getRecipientCell().equals(recipient)) {
                matches.add(m);
            }
        }
        for (Message m : storedMessages) {
            if (m.getRecipientCell().equals(recipient)) {
                matches.add(m);
            }
        }
        return matches;
    }

    public static String deleteByMessageHash(String hash) {
        if (hash == null) {
            return "Message with hash not found.";
        }
        Iterator<Message> sentIt = sentMessages.iterator();
        while (sentIt.hasNext()) {
            Message m = sentIt.next();
            if (m.getMessageHash().equalsIgnoreCase(hash)) {
                sentIt.remove();
                messageHashes.removeIf(h -> h.equalsIgnoreCase(hash));
                messageIds.remove(m.getMessageId());
                if (totalSentMessages > 0) {
                    totalSentMessages--;
                }
                return "Message \"" + m.getContent() + "\" successfully deleted.";
            }
        }

        Iterator<Message> storedIt = storedMessages.iterator();
        while (storedIt.hasNext()) {
            Message m = storedIt.next();
            if (m.getMessageHash().equalsIgnoreCase(hash)) {
                storedIt.remove();
                messageHashes.removeIf(h -> h.equalsIgnoreCase(hash));
                messageIds.remove(m.getMessageId());
                return "Message \"" + m.getContent() + "\" successfully deleted.";
            }
        }
        return "Message with hash not found.";
    }

    public static String displaySentReport() {
        if (sentMessages.isEmpty() && storedMessages.isEmpty()) {
            return "No messages in report.";
        }
        StringBuilder sb = new StringBuilder("=== Full Messages Report ===\n");
        for (Message m : sentMessages) {
            sb.append("[SENT] Hash: ").append(m.getMessageHash())
              .append(" | ID: ").append(m.getMessageId())
              .append(" | Recipient: ").append(m.getRecipientCell())
              .append(" | Message: ").append(m.getContent()).append("\n");
        }
        for (Message m : storedMessages) {
            sb.append("[STORED] Hash: ").append(m.getMessageHash())
              .append(" | ID: ").append(m.getMessageId())
              .append(" | Recipient: ").append(m.getRecipientCell())
              .append(" | Message: ").append(m.getContent()).append("\n");
        }
        return sb.toString().trim();
    }

    public static void clearAllCollections() {
        sentMessages.clear();
        storedMessages.clear();
        disregardedMessages.clear();
        messageHashes.clear();
        messageIds.clear();
        totalSentMessages = 0;
    }

    public static int returnTotalMessages() {
        return totalSentMessages;
    }

    public static List<Message> getSentMessages() {
        return sentMessages;
    }

    public static List<Message> getStoredMessages() {
        return storedMessages;
    }

    public static List<Message> getDisregardedMessages() {
        return disregardedMessages;
    }

    public static List<String> getMessageHashes() {
        return messageHashes;
    }

    public static List<String> getMessageIds() {
        return messageIds;
    }

    public String getMessageId() {
        return messageId;
    }

    public int getMessageNumber() {
        return messageNumber;
    }

    public String getRecipientCell() {
        return recipientCell;
    }

    public String getContent() {
        return content;
    }

    public String getMessageHash() {
        return messageHash;
    }

    public String getStatus() {
        return status;
    }
}
