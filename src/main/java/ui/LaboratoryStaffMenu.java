
package com.schoollaboratory.ui;

import com.schoollaboratory.dao.EquipmentDao;
import com.schoollaboratory.model.Equipment;
import com.schoollaboratory.model.User;

import java.util.List;
import java.util.Scanner;

public class LaboratoryStaffMenu {

    private final Scanner scanner;
    private final EquipmentDao equipmentDao;

    public LaboratoryStaffMenu(Scanner scanner) {
        this.scanner = scanner;
        this.equipmentDao = new EquipmentDao();
    }

    // Laboratory Staff main menu
    public boolean showMenu(User user) {

        while (true) {

            System.out.println("\n==================================");
            System.out.println("       LABORATORY STAFF MENU");
            System.out.println("==================================");
            System.out.println("Welcome, " + user.name());
            System.out.println("1. Add Equipment");
            System.out.println("2. View All Equipment");
            System.out.println("3. Update Equipment");
            System.out.println("4. Delete Equipment");
            System.out.println("5. Logout");
            System.out.println("6. Exit");
            System.out.println("----------------------------------");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1" -> addEquipment(user);

                case "2" -> viewAllEquipment();

                case "3" -> updateEquipment(user);

                case "4" -> deleteEquipment(user);

                case "5" -> {
                    System.out.println("\nYou have logged out.");
                    return true;
                }

                case "6" -> {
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

    // Validate equipment condition
    private String readCondition() {

        while (true) {

            System.out.print(
                    "Condition (Good / Damaged / Under Repair): "
            );

            String condition = scanner.nextLine().trim();

            if (condition.equalsIgnoreCase("Good")) {
                return "Good";
            }

            if (condition.equalsIgnoreCase("Damaged")) {
                return "Damaged";
            }

            if (condition.equalsIgnoreCase("Under Repair")) {
                return "Under Repair";
            }

            System.out.println(
                    "Invalid condition! Please enter Good, Damaged, or Under Repair."
            );
        }
    }

    // Read a valid equipment ID
    private int readEquipmentId() {

        while (true) {

            System.out.print("Enter Equipment ID: ");
            String input = scanner.nextLine().trim();

            try {
                int equipmentId = Integer.parseInt(input);

                if (equipmentId > 0) {
                    return equipmentId;
                }

                System.out.println("Equipment ID must be greater than zero.");

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid numeric ID.");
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
            System.out.println("Transaction recorded in the activity logs.");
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
                "ID",
                "EQUIPMENT NAME",
                "CATEGORY",
                "LOCATION",
                "CONDITION"
        );

        System.out.println(
                "-----------------------------------------------------------------------------------------------"
        );

        for (Equipment equipment : equipmentList) {

            System.out.printf(
                    "%-8d | %-22s | %-25s | %-22s | %-15s%n",
                    equipment.equipmentId(),
                    equipment.equipmentName(),
                    equipment.category(),
                    equipment.location(),
                    equipment.conditionStatus()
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

        int equipmentId = readEquipmentId();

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
        System.out.println("Enter the updated equipment information.");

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
            System.out.println("Transaction recorded in the activity logs.");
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

        int equipmentId = readEquipmentId();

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

        System.out.print("Are you sure you want to delete this equipment? (Y/N): ");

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
            System.out.println("Transaction recorded in the activity logs.");
        } else {
            System.out.println("\nFailed to delete equipment.");
        }
    }
}
