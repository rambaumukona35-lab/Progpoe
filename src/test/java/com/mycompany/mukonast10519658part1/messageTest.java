package com.mycompany.mukonast10519658part1;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class messageTest {

    @BeforeEach
    void resetState() {
        Message.clearAllCollections();
    }

    @Test
    void testMessageValidationAndHash() {
        Message msg = new Message(1, "+27839876543", "Hi there testing QuickChat");
        assertTrue(msg.checkMessageId());
        assertTrue(msg.checkRecipientCell());
        assertEquals("Message ready to send.", msg.validateMessageLength());
        assertTrue(msg.getMessageHash().endsWith(":1:HIQUICKCHAT"));
    }

    @Test
    void testSentMessagesArrayPopulated() {
        Message m1 = new Message(1, "+27834557896", "Did you get the cake?");
        m1.handleMessageAction(1);

        Message m4 = new Message(4, "+27838884567", "It is dinner time !");
        m4.handleMessageAction(1);

        assertEquals(2, Message.getSentMessages().size());
        assertEquals(2, Message.getMessageHashes().size());
        assertEquals(2, Message.getMessageIds().size());
        assertEquals("Did you get the cake?", Message.getSentMessages().get(0).getContent());
        assertEquals("It is dinner time !", Message.getSentMessages().get(1).getContent());
    }

    @Test
    void testDisplayLongestMessageIncludesStored() {
        Message m1 = new Message(1, "+27834557896", "Did you get the cake?");
        m1.handleMessageAction(1);

        Message m2 = new Message(2, "+27838884567", "Where are you? You are late! I have asked you to be on time.");
        m2.handleMessageAction(2);

        assertEquals("Where are you? You are late! I have asked you to be on time.", Message.findLongestSentMessage());
    }

    @Test
    void testSearchForMessageId() {
        Message m4 = new Message(4, "+27838884567", "It is dinner time !");
        m4.handleMessageAction(1);

        Message found = Message.searchByMessageId(m4.getMessageId());
        assertNotNull(found);
        assertEquals("It is dinner time !", found.getContent());
    }

    @Test
    void testSearchMessagesByRecipient() {
        Message m2 = new Message(2, "+27838884567", "Where are you? You are late! I have asked you to be on time.");
        m2.handleMessageAction(2);

        Message m5 = new Message(5, "+27838884567", "Ok, I am leaving without you.");
        m5.handleMessageAction(2);

        List<Message> results = Message.searchByRecipient("+27838884567");
        assertEquals(2, results.size());
    }

    @Test
    void testDeleteMessageUsingHash() {
        Message m2 = new Message(2, "+27838884567", "Where are you? You are late! I have asked you to be on time.");
        m2.handleMessageAction(2);

        String response = Message.deleteByMessageHash(m2.getMessageHash());
        assertEquals("Message \"Where are you? You are late! I have asked you to be on time.\" successfully deleted.", response);
        assertTrue(Message.getStoredMessages().isEmpty());
    }

    @Test
    void testDisplayFullReport() {
        Message m1 = new Message(1, "+27834557896", "Did you get the cake?");
        m1.handleMessageAction(1);

        Message m2 = new Message(2, "+27838884567", "Where are you?");
        m2.handleMessageAction(2);

        String report = Message.displaySentReport();
        assertTrue(report.contains("Did you get the cake?"));
        assertTrue(report.contains("Where are you?"));
        assertTrue(report.contains(m2.getMessageHash()));
    }
}
