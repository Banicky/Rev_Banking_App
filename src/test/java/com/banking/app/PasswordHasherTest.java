package com.banking.app;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PasswordHasherTest {
    
    @Test
    void passwordGetsHashed() {
        String pass = "Password!";
        assertNotEquals(pass, PasswordHasher.hash(pass));
    }

    @Test
    void checkPasswordWorks() {
        String pass = "Password!"; 
        String hashedPass = PasswordHasher.hash(pass);
        assertTrue(PasswordHasher.checkPassword(pass, hashedPass));
    }

    @Test 
    // methodName_condition_expectedResult naming convention
    void checkPassword_wrongPass_reject() {
        String inputPass = "password1";
        String pass = "Password!"; 
        String hashedPass = PasswordHasher.hash(pass);
        assertFalse(PasswordHasher.checkPassword(inputPass, hashedPass));
    }

}
