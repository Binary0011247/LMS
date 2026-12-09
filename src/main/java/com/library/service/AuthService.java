package com.library.service;

import com.library.dao.MemberDao;
import com.library.dao.UserDao;
import com.library.exception.AuthenticationException;
import com.library.model.Member;
import com.library.model.Student;
import com.library.model.User;
import com.library.util.PasswordUtil;
import com.library.util.Transactions;

public class AuthService {
    private final UserDao userDao;
    private final MemberDao memberDao;

    public AuthService(UserDao userDao, MemberDao memberDao) {
        this.userDao = userDao;
        this.memberDao = memberDao;
    }

    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new AuthenticationException("Invalid username or password.");
        }
        String key = username.trim().toLowerCase();
        return Transactions.read(connection -> {
            User user = userDao.findByUsername(connection, key)
                    .orElseThrow(() -> new AuthenticationException("Invalid username or password."));
            if (!PasswordUtil.matches(password, user.getPasswordHash())) {
                throw new AuthenticationException("Invalid username or password.");
            }
            if (user instanceof Student student) {
                Member member = memberDao.findById(connection, student.getMemberId())
                        .orElseThrow(() -> new AuthenticationException("Invalid username or password."));
                if (!member.isActive()) {
                    throw new AuthenticationException(
                            "This account has been deactivated. Contact the library admin.");
                }
            }
            return user;
        });
    }
}
