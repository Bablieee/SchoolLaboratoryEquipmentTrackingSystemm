package com.schoollaboratory.model;

public record BorrowingTransaction(
        int transactionId,
        int equipmentId,
        int userId,
        String borrowerName,
        String borrowDate,
        String dueDate,
        String returnDate,
        String status,
        String conditionOnReturn
) {
}
