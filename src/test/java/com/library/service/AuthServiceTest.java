package com.library.service;

import com.library.exception.AuthenticationException;
import com.library.model.Admin;
import com.library.model.Student;
import com.library.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest extends ServiceTestSupport {
    @Test
    void login_acceptsSeededAdmin() {
        User user = authService.login("Admin", "admin123");

        assertInstanceOf(Admin.class, user);
        assertEquals("admin", user.getUsername());
    }

    @Test
    void login_rejectsWrongPasswordWithoutSayingWhichFieldFailed() {
        AuthenticationException exception = assertThrows(AuthenticationException.class,
                () -> authService.login("admin", "not-the-password"));

        assertEquals("Invalid username or password.", exception.getMessage());
    }

    @Test
    void register_thenStudentCanLoginUntilDeactivated() {
        Student registered = memberService.register(
                "Asha Rao", "asha@college.edu", "9876543210", "Asha", "secret1");

        User loggedIn = authService.login("asha", "secret1");
        Student student = assertInstanceOf(Student.class, loggedIn);
        assertEquals(registered.getMemberId(), student.getMemberId());

        memberService.setActive(student.getMemberId(), false);
        AuthenticationException exception = assertThrows(AuthenticationException.class,
                () -> authService.login("asha", "secret1"));
        assertTrue(exception.getMessage().contains("deactivated"));
    }
}
