
package com.schoollaboratory.ui;

import com.schoollaboratory.dao.EquipmentDao;
import com.schoollaboratory.dao.BorrowingTransactionDao;
import com.schoollaboratory.model.Equipment;
import com.schoollaboratory.model.BorrowingTransaction;
import com.schoollaboratory.model.User;

import java.util.List;
import java.util.Scanner;

public class LaboratoryStaffMenu {

    private final Scanner scanner;
    private final EquipmentDao equipmentDao;
    private final BorrowingTransactionDao borrowingTransactionDao;

    public LaboratoryStaffMenu(Scanner scanner) {
        this.scanner = scanner;
        this.equipmentDao = new EquipmentDao();
        this.borrowingTransactionDao = new BorrowingTransactionDao();
    }

    // Laboratory Staff main menu
    public boolean showMenu(User user) {

        while (true) {

            System.out.println("\n==================================");
            System.out.println("       LABORATORY STAFF MENU");
            System.out.println("==================================");
            System.out.println("Welcome, " + user.name());
            System.out.println("----------------------------------");
            System.out.println("1. Add Equipment");
            System.out.println("2. View All Equipment");
            System.out.println("3. Update Equipment");
            System.out.println("4. Delete Equipment");
            System.out.println("5. Borrow Equipment");
            System.out.println("6. View Borrowing Transactions");
            System.out.println("7. Return Equipment");
            System.out.println("8. Logout");
            System.out.println("9. Exit");
            System.out.println("----------------------------------");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addEquipment(user);
                case "2" -> viewAllEquipment();
                case "3" -> updateEquipment(user);
                case "4" -> deleteEquipment(user);
                case "5" -> borrowEquipment(user);
                case "6" -> viewBorrowingTransactions(user);
                case "7" -> returnEquipment(user);

                case "8" -> {
                    System.out.println("\nYou have logged out.");
                    return true;
                }

                case "9" -> {
                    System.out.println("\nThank you for using the system!");
                    return false;
                }

                default ->
                        System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    // Get non-empty input
    private String readRequiredInput(String prompt) {

        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();

            if (!value.isEmpty()) {
                return value;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    // Read a positive numeric ID
    private int readPositiveId(String prompt) {

        while (true) {

            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                int id = Integer.parseInt(input);

                if (id > 0) {
                    return id;
                }

                System.out.println("ID must be greater than zero.");

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid numeric ID.");
            }
        }
    }

    // Validate equipment condition
    private String readCondition() {

        while (true) {

            System.out.println("\nEquipment Condition:");
            System.out.println("1. GOOD");
            System.out.println("2. DAMAGED");
            System.out.print("Enter condition: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1", "GOOD" -> {
                    return "GOOD";
                }

                case "2", "DAMAGED" -> {
                    return "DAMAGED";
                }

                default ->
                        System.out.println("Please select GOOD or DAMAGED.");
            }
        }
    }

    // Validate condition when equipment is returned
    private String readReturnCondition() {

        while (true) {

            System.out.println("\nCondition of Returned Equipment:");
            System.out.println("1. GOOD");
            System.out.println("2. DAMAGED");
            System.out.print("Enter condition: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1", "GOOD" -> {
                    return "GOOD";
                }

                case "2", "DAMAGED" -> {
                    return "DAMAGED";
                }

                default ->
                        System.out.println("Please select GOOD or DAMAGED.");
            }
        }
    }

    // Add new laboratory equipment
    private void addEquipment(User user) {

        System.out.println("\n========== ADD EQUIPMENT ==========");

        String equipmentName = readRequiredInput("Equipment Name: ");
        String category = readRequiredInput("Category: ");
        String location = readRequiredInput("Location: ");
        String conditionStatus = readCondition();

        boolean added = equipmentDao.addEquipment(
                equipmentName,
                category,
                location,
                conditionStatus,
                user.id()
        );

        if (added) {
            System.out.println("\nEquipment added successfully!");
            System.out.println("Activity recorded in the system logs.");
        } else {
            System.out.println("\nFailed to add equipment.");
        }
    }

    // View all laboratory equipment
    private void viewAllEquipment() {

        System.out.println("\n========== ALL LABORATORY EQUIPMENT ==========");

        List<Equipment> equipmentList = equipmentDao.getAllEquipment();

        if (equipmentList.isEmpty()) {
            System.out.println("No equipment records found.");
            return;
        }

        System.out.printf(
                "%-8s | %-22s | %-25s | %-22s | %-15s%n",
                "ID", "EQUIPMENT NAME", "CATEGORY",
                "LOCATION", "CONDITION"
        );

        System.out.println(
                "-----------------------------------------------------------------------------------------------"
        );

        for (Equipment equipment : equipmentList) {

            System.out.printf(
                    "%-8d | %-22s | %-25s | %-22s | %-15s%n",
                    equipment.equipmentId(),
                    fit(equipment.equipmentName(), 22),
                    fit(equipment.category(), 25),
                    fit(equipment.location(), 22),
                    fit(equipment.conditionStatus(), 15)
            );
        }

        System.out.println(
                "-----------------------------------------------------------------------------------------------"
        );
    }

    // Update existing equipment
    private void updateEquipment(User user) {

        System.out.println("\n========== UPDATE EQUIPMENT ==========");

        List<Equipment> equipmentList = equipmentDao.getAllEquipment();

        if (equipmentList.isEmpty()) {
            System.out.println("No equipment records available to update.");
            return;
        }

        viewAllEquipment();

        int equipmentId = readPositiveId("Enter Equipment ID: ");

        Equipment selectedEquipment = null;

        for (Equipment equipment : equipmentList) {
            if (equipment.equipmentId() == equipmentId) {
                selectedEquipment = equipment;
                break;
            }
        }

        if (selectedEquipment == null) {
            System.out.println("Equipment ID not found.");
            return;
        }

        System.out.println("\nUpdating: " + selectedEquipment.equipmentName());

        String equipmentName = readRequiredInput("Equipment Name: ");
        String category = readRequiredInput("Category: ");
        String location = readRequiredInput("Location: ");
        String conditionStatus = readCondition();

        boolean updated = equipmentDao.updateEquipment(
                equipmentId,
                equipmentName,
                category,
                location,
                conditionStatus,
                user.id()
        );

        if (updated) {
            System.out.println("\nEquipment updated successfully!");
            System.out.println("Activity recorded in the system logs.");
        } else {
            System.out.println("\nFailed to update equipment.");
        }
    }

    // Delete existing equipment
    private void deleteEquipment(User user) {

        System.out.println("\n========== DELETE EQUIPMENT ==========");

        List<Equipment> equipmentList = equipmentDao.getAllEquipment();

        if (equipmentList.isEmpty()) {
            System.out.println("No equipment records available to delete.");
            return;
        }

        viewAllEquipment();

        int equipmentId = readPositiveId("Enter Equipment ID: ");

        Equipment selectedEquipment = null;

        for (Equipment equipment : equipmentList) {
            if (equipment.equipmentId() == equipmentId) {
                selectedEquipment = equipment;
                break;
            }
        }

        if (selectedEquipment == null) {
            System.out.println("Equipment ID not found.");
            return;
        }

        System.out.println(
                "\nSelected equipment: " + selectedEquipment.equipmentName()
        );

        System.out.print(
                "Are you sure you want to delete this equipment? (Y/N): "
        );

        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("Y")) {
            System.out.println("Delete operation cancelled.");
            return;
        }

        boolean deleted = equipmentDao.deleteEquipment(
                equipmentId,
                user.id()
        );

        if (deleted) {
            System.out.println("\nEquipment deleted successfully!");
            System.out.println("Activity recorded in the system logs.");
        } else {
            System.out.println(
                    "\nFailed to delete equipment. It may have existing borrowing records."
            );
        }
    }

    // Borrow equipment
    private void borrowEquipment(User user) {

        System.out.println("\n========== BORROW EQUIPMENT ==========");

        List<Equipment> equipmentList = equipmentDao.getAllEquipment();

        if (equipmentList.isEmpty()) {
            System.out.println("No equipment records available.");
            return;
        }

        viewAllEquipment();

        int equipmentId = readPositiveId("Enter Equipment ID to borrow: ");

        Equipment selectedEquipment = null;

        for (Equipment equipment : equipmentList) {
            if (equipment.equipmentId() == equipmentId) {
                selectedEquipment = equipment;
                break;
            }
        }

        if (selectedEquipment == null) {
            System.out.println("Equipment ID not found.");
            return;
        }

        if (!"GOOD".equalsIgnoreCase(selectedEquipment.conditionStatus())) {
            System.out.println(
                    "This equipment is damaged and cannot be borrowed."
            );
            return;
        }

        System.out.println(
                "\nSelected Equipment: " + selectedEquipment.equipmentName()
        );

        String borrowerName = readRequiredInput("Borrower's Name: ");
        String borrowDate = readRequiredInput("Borrow Date (YYYY-MM-DD): ");
        String dueDate = readRequiredInput("Due Date (YYYY-MM-DD): ");

        boolean borrowed = borrowingTransactionDao.borrowEquipment(
                equipmentId,
                borrowerName,
                borrowDate,
                dueDate,
                user.id()
        );

        if (borrowed) {
            System.out.println("Borrowing transaction saved successfully!");
        } else {
            System.out.println("Borrowing transaction was not completed.");
        }
    }

    // View all borrowing transactions
    private void viewBorrowingTransactions(User user) {

        System.out.println("\n========== BORROWING TRANSACTIONS ==========");

        borrowingTransactionDao.refreshOverdueStatuses(user.id());

        List<BorrowingTransaction> transactions =
                borrowingTransactionDao.getAllTransactions();

        if (transactions.isEmpty()) {
            System.out.println("No borrowing transactions found.");
            return;
        }

        System.out.printf(
                "%-8s | %-8s | %-8s | %-18s | %-12s | %-12s | %-12s | %-10s%n",
                "TRANS ID", "EQUIP ID", "USER ID", "BORROWER",
                "BORROW DATE", "DUE DATE", "RETURN DATE", "STATUS"
        );

        System.out.println(
                "----------------------------------------------------------------------------------------------------------------"
        );

        for (BorrowingTransaction transaction : transactions) {

            System.out.printf(
                    "%-8d | %-8d | %-8d | %-18s | %-12s | %-12s | %-12s | %-10s%n",
                    transaction.transactionId(),
                    transaction.equipmentId(),
                    transaction.userId(),
                    fit(transaction.borrowerName(), 18),
                    transaction.borrowDate(),
                    transaction.dueDate(),
                    transaction.returnDate() == null
                            ? "Not returned"
                            : transaction.returnDate(),
                    transaction.status()
            );
        }

        System.out.println(
                "----------------------------------------------------------------------------------------------------------------"
        );
    }

    // Return borrowed equipment
    private void returnEquipment(User user) {

        System.out.println("\n========== RETURN EQUIPMENT ==========");

        borrowingTransactionDao.refreshOverdueStatuses(user.id());

        List<BorrowingTransaction> transactions =
                borrowingTransactionDao.getAllTransactions();

        boolean hasActiveTransactions = false;

        for (BorrowingTransaction transaction : transactions) {

            if (transaction.status().equalsIgnoreCase("BORROWED")
                    || transaction.status().equalsIgnoreCase("OVERDUE")) {

                hasActiveTransactions = true;
                break;
            }
        }

        if (!hasActiveTransactions) {
            System.out.println("No active borrowing transactions to return.");
            return;
        }

        System.out.printf(
                "%-10s | %-10s | %-20s | %-12s | %-12s | %-10s%n",
                "TRANS ID", "EQUIP ID", "BORROWER",
                "BORROW DATE", "DUE DATE", "STATUS"
        );

        System.out.println(
                "--------------------------------------------------------------------------------"
        );

        for (BorrowingTransaction transaction : transactions) {

            if (transaction.status().equalsIgnoreCase("BORROWED")
                    || transaction.status().equalsIgnoreCase("OVERDUE")) {

                System.out.printf(
                        "%-10d | %-10d | %-20s | %-12s | %-12s | %-10s%n",
                        transaction.transactionId(),
                        transaction.equipmentId(),
                        fit(transaction.borrowerName(), 20),
                        transaction.borrowDate(),
                        transaction.dueDate(),
                        transaction.status()
                );
            }
        }

        System.out.println(
                "--------------------------------------------------------------------------------"
        );

        int transactionId = readPositiveId(
                "Enter Transaction ID to return: "
        );

        BorrowingTransaction selectedTransaction = null;

        for (BorrowingTransaction transaction : transactions) {

            if (transaction.transactionId() == transactionId
                    && (transaction.status().equalsIgnoreCase("BORROWED")
                    || transaction.status().equalsIgnoreCase("OVERDUE"))) {

                selectedTransaction = transaction;
                break;
            }
        }

        if (selectedTransaction == null) {
            System.out.println(
                    "Invalid transaction ID or transaction already returned."
            );
            return;
        }

        String returnDate = readRequiredInput(
                "Return Date (YYYY-MM-DD): "
        );

        String conditionOnReturn = readReturnCondition();

        boolean returned = borrowingTransactionDao.returnEquipment(
                transactionId,
                returnDate,
                conditionOnReturn,
                user.id()
        );

        if (returned) {
            System.out.println("\nEquipment return completed successfully!");
        } else {
            System.out.println("\nEquipment return was not completed.");
        }
    }

    // Limit text to fit table columns
    private String fit(String value, int width) {

        if (value == null) {
            return "";
        }

        if (value.length() > width) {
            return value.substring(0, width - 3) + "...";
        }

        return value;
    }
}
