package com.library.service;

import com.library.dao.MemberDao;
import com.library.dao.UserDao;
import com.library.exception.NotFoundException;
import com.library.exception.ValidationException;
import com.library.model.Member;
import com.library.model.Role;
import com.library.model.Student;
import com.library.util.PasswordUtil;
import com.library.util.Transactions;
import com.library.util.Validators;

import java.util.List;

public class MemberService {
    private final MemberDao memberDao;
    private final UserDao userDao;

    public MemberService(MemberDao memberDao, UserDao userDao) {
        this.memberDao = memberDao;
        this.userDao = userDao;
    }

    public Student register(String name, String email, String phone, String username, String password) {
        String cleanName = Validators.requiredText(name, "Name");
        String cleanEmail = Validators.email(email);
        String cleanPhone = Validators.phone(phone);
        String cleanUsername = Validators.username(username);
        String cleanPassword = Validators.password(password);
        String passwordHash = PasswordUtil.hash(cleanPassword);

        return Transactions.write(connection -> {
            if (memberDao.findByEmail(connection, cleanEmail).isPresent()) {
                throw new ValidationException("A member with email " + cleanEmail + " already exists.");
            }
            if (userDao.findByUsername(connection, cleanUsername).isPresent()) {
                throw new ValidationException("Username \"" + cleanUsername + "\" is already taken.");
            }
            long memberId = memberDao.insert(connection, cleanName, cleanEmail, cleanPhone);
            long userId = userDao.insert(connection, cleanUsername, passwordHash, Role.STUDENT, memberId);
            return new Student(userId, cleanUsername, passwordHash, memberId);
        });
    }

    public Member update(long id, String name, String email, String phone) {
        String cleanName = Validators.requiredText(name, "Name");
        String cleanEmail = Validators.email(email);
        String cleanPhone = Validators.phone(phone);

        return Transactions.write(connection -> {
            memberDao.findById(connection, id)
                    .orElseThrow(() -> new NotFoundException("Student member not found."));
            memberDao.findByEmail(connection, cleanEmail).ifPresent(other -> {
                if (other.getId() != id) {
                    throw new ValidationException("A member with email " + cleanEmail + " already exists.");
                }
            });
            memberDao.update(connection, id, cleanName, cleanEmail, cleanPhone);
            return memberDao.findById(connection, id)
                    .orElseThrow(() -> new NotFoundException("Student member not found."));
        });
    }

    public Member setActive(long id, boolean active) {
        return Transactions.write(connection -> {
            memberDao.findById(connection, id)
                    .orElseThrow(() -> new NotFoundException("Student member not found."));
            memberDao.updateActive(connection, id, active);
            return memberDao.findById(connection, id)
                    .orElseThrow(() -> new NotFoundException("Student member not found."));
        });
    }

    public Member getMember(long id) {
        return Transactions.read(connection -> memberDao.findById(connection, id)
                .orElseThrow(() -> new NotFoundException("Student member not found.")));
    }

    public List<Member> listAll() {
        return Transactions.read(memberDao::findAll);
    }
}
