package com.schoollaboratory.ui;

import com.schoollaboratory.dao.EquipmentDao;
import com.schoollaboratory.model.Equipment;
import com.schoollaboratory.model.User;

import java.util.List;
import java.util.Scanner;

public class EquipmentViewerMenu {

    private final Scanner scanner;
    private final EquipmentDao equipmentDao;

    public EquipmentViewerMenu(Scanner scanner) {
        this.scanner = scanner;
        this.equipmentDao = new EquipmentDao();
    }

    public boolean showMenu(User user) {

        while (true) {

            System.out.println("\n==================================");
            System.out.println("       EQUIPMENT VIEWER MENU");
            System.out.println("==================================");
            System.out.println("Welcome, " + user.name());
            System.out.println("----------------------------------");
            System.out.println("1. View All Laboratory Equipment");
            System.out.println("2. Logout");
            System.out.println("3. Exit");
            System.out.println("----------------------------------");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1" -> viewAllEquipment();

                case "2" -> {
                    System.out.println("\nYou have logged out.");
                    return true;
                }

                case "3" -> {
                    System.out.println("\nThank you for using the system!");
                    return false;
                }

                default ->
                        System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    // Display all laboratory equipment
    private void viewAllEquipment() {

        System.out.println("\n========== ALL LABORATORY EQUIPMENT ==========");

        List<Equipment> equipmentList =
                equipmentDao.getAllEquipment();

        if (equipmentList.isEmpty()) {
            System.out.println("No equipment records found.");
            return;
        }

        System.out.printf(
                "%-5s | %-25s | %-18s | %-18s | %-15s%n",
                "ID",
                "EQUIPMENT NAME",
                "CATEGORY",
                "LOCATION",
                "CONDITION"
        );

        System.out.println(
                "----------------------------------------------------------------------------------------------"
        );

        for (Equipment equipment : equipmentList) {

            System.out.printf(
                    "%-5d | %-25s | %-18s | %-18s | %-15s%n",
                    equipment.equipmentId(),
                    fit(equipment.equipmentName(), 25),
                    fit(equipment.category(), 18),
                    fit(equipment.location(), 18),
                    fit(equipment.conditionStatus(), 15)
            );
        }

        System.out.println(
                "----------------------------------------------------------------------------------------------"
        );
    }

    // Limit text to fit the table columns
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