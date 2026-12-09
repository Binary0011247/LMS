package com.library.service;

import com.library.dao.IssueDao;
import com.library.exception.ValidationException;
import com.library.model.IssueRecord;
import com.library.util.Transactions;

import java.time.LocalDate;
import java.util.List;

public class ReportService {
    private final IssueDao issueDao;

    public ReportService(IssueDao issueDao) {
        this.issueDao = issueDao;
    }

    public List<IssueRecord> currentlyIssued() {
        return Transactions.read(issueDao::findOpen);
    }

    public List<IssueRecord> overdueBooks() {
        return overdueBooks(LocalDate.now());
    }

    public List<IssueRecord> overdueBooks(LocalDate today) {
        if (today == null) {
            throw new ValidationException("Report date is required.");
        }
        return Transactions.read(connection -> issueDao.findOverdue(connection, today));
    }

    public List<IssueRecord> memberHistory(long memberId) {
        return Transactions.read(connection -> {
            List<IssueRecord> history = issueDao.findByMember(connection, memberId);
            return history;
        });
    }

    public double totalLateFees(List<IssueRecord> records) {
        return records.stream().mapToDouble(IssueRecord::getLateFee).sum();
    }
}
