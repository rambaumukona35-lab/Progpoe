/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package com.mycompany.mukonast10519658part1;


import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoginTest {

    @Test
    void testValidAndInvalidUsernames() {
        Login login = new Login();
        assertTrue(login.checkUserName("m_1"));
        assertFalse(login.checkUserName("mukona_long"));
        assertFalse(login.checkUserName("ab1"));
    }

    @Test
    void testPasswordComplexity() {
        Login login = new Login();
        assertTrue(login.checkPasswordComplexity("Pass@123"));
        assertFalse(login.checkPasswordComplexity("pass123"));
        assertFalse(login.checkPasswordComplexity("Password!"));
    }

    @Test
    void testCellPhoneValidation() {
        Login login = new Login();
        assertTrue(login.checkCellPhoneNumber("+27821234567"));
        assertFalse(login.checkCellPhoneNumber("0821234567"));
    }

    @Test
    void testRegisterAndLoginFlow() {
        Login login = new Login();
        String result = login.registerUser("m_1", "Pass@123", "+27821234567", "Mukona", "Rambau");
        assertTrue(result.contains("Cell phone number successfully added."));
        assertTrue(login.loginUser("m_1", "Pass@123"));
        assertFalse(login.loginUser("m_1", "Wrong@123"));
        assertEquals("Welcome Mukona, Rambau it is great to see you again.", login.returnLoginStatus(true));
    }
}

