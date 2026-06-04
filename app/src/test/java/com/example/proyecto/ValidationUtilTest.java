package com.example.proyecto;

import com.example.proyecto.utils.ValidationUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class ValidationUtilTest {

    @Test
    public void testValidEmail() {
        assertTrue(ValidationUtil.isValidEmail("test@example.com"));
        assertTrue(ValidationUtil.isValidEmail("user.name@domain.co.uk"));
    }

    @Test
    public void testInvalidEmail() {
        assertFalse(ValidationUtil.isValidEmail("invalid.email"));
        assertFalse(ValidationUtil.isValidEmail("@domain.com"));
        assertFalse(ValidationUtil.isValidEmail("user@"));
        assertFalse(ValidationUtil.isValidEmail(null));
        assertFalse(ValidationUtil.isValidEmail(""));
    }

    @Test
    public void testValidPassword() {
        assertTrue(ValidationUtil.isValidPassword("password123"));
        assertTrue(ValidationUtil.isValidPassword("123456"));
    }

    @Test
    public void testInvalidPassword() {
        assertFalse(ValidationUtil.isValidPassword("12345"));
        assertFalse(ValidationUtil.isValidPassword(""));
        assertFalse(ValidationUtil.isValidPassword(null));
    }

    @Test
    public void testGetPasswordErrorMessage() {
        assertNull(ValidationUtil.getPasswordErrorMessage("password123"));
        assertNotNull(ValidationUtil.getPasswordErrorMessage("12345"));
        assertNotNull(ValidationUtil.getPasswordErrorMessage(""));
        assertNotNull(ValidationUtil.getPasswordErrorMessage(null));
    }

    @Test
    public void testGetEmailErrorMessage() {
        assertNull(ValidationUtil.getEmailErrorMessage("test@example.com"));
        assertNotNull(ValidationUtil.getEmailErrorMessage("invalid"));
        assertNotNull(ValidationUtil.getEmailErrorMessage(""));
    }

    @Test
    public void testValidCourseName() {
        assertTrue(ValidationUtil.isValidCourseName("Android Development"));
        assertTrue(ValidationUtil.isValidCourseName("Python"));
    }

    @Test
    public void testInvalidCourseName() {
        assertFalse(ValidationUtil.isValidCourseName("ab"));
        assertFalse(ValidationUtil.isValidCourseName(""));
        assertFalse(ValidationUtil.isValidCourseName(null));
    }

    @Test
    public void testValidUsername() {
        assertTrue(ValidationUtil.isValidUsername("john_doe"));
        assertTrue(ValidationUtil.isValidUsername("user123"));
    }

    @Test
    public void testInvalidUsername() {
        assertFalse(ValidationUtil.isValidUsername("ab"));
        assertFalse(ValidationUtil.isValidUsername(""));
        assertFalse(ValidationUtil.isValidUsername(null));
    }
}
