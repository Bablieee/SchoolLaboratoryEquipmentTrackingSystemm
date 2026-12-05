
package com.schoollaboratory.ui;

import com.schoollaboratory.dao.DatabaseConnection;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ReportMenu {

    private final Scanner scanner;

    public ReportMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    private static class ReportData {

        int totalEquipment;
        int totalBorrowed;
        int totalReturned;
        int totalOverdue;

        List<String> categories = new ArrayList<>();
        List<String> conditions = new ArrayList<>();
    }

    // Display report menu
    public void showMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n==========================================");
            System.out.println("       ANALYTICAL SUMMARY REPORT");
            System.out.println("==========================================");
            System.out.println("1. View Analytical Summary");
            System.out.println("2. Export Report as PDF");
            System.out.println("0. Back");
            System.out.println("==========================================");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1" -> displayReport();

                case "2" -> exportPDF();

                case "0" -> running = false;

                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // Retrieve report data from the database
    private ReportData generateReportData() throws SQLException {

        ReportData data = new ReportData();

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            // Total equipment
            String equipmentSql =
                    "SELECT COUNT(*) FROM equipment";

            try (PreparedStatement statement =
                         connection.prepareStatement(equipmentSql);
                 ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    data.totalEquipment = resultSet.getInt(1);
                }
            }

            // Equipment grouped by category
            String categorySql = """
                    SELECT category, COUNT(*) AS total
                    FROM equipment
                    GROUP BY category
                    ORDER BY category
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(categorySql);
                 ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    data.categories.add(
                            resultSet.getString("category")
                                    + ": "
                                    + resultSet.getInt("total")
                    );
                }
            }

            // Equipment grouped by condition
            // UPPER and TRIM combine values such as "Good" and "GOOD".
            String conditionSql = """
                    SELECT UPPER(TRIM(condition_status)) AS condition_status,
                           COUNT(*) AS total
                    FROM equipment
                    GROUP BY UPPER(TRIM(condition_status))
                    ORDER BY UPPER(TRIM(condition_status))
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(conditionSql);
                 ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    data.conditions.add(
                            resultSet.getString("condition_status")
                                    + ": "
                                    + resultSet.getInt("total")
                    );
                }
            }

            // Borrowing transaction summary
            String transactionSql = """
                    SELECT
                        COALESCE(SUM(CASE
                            WHEN status = 'BORROWED'
                            THEN 1 ELSE 0 END), 0) AS borrowed,

                        COALESCE(SUM(CASE
                            WHEN status = 'RETURNED'
                            THEN 1 ELSE 0 END), 0) AS returned,

                        COALESCE(SUM(CASE
                            WHEN status = 'OVERDUE'
                            THEN 1 ELSE 0 END), 0) AS overdue

                    FROM borrowing_transactions
                    """;

            try (PreparedStatement statement =
                         connection.prepareStatement(transactionSql);
                 ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    data.totalBorrowed =
                            resultSet.getInt("borrowed");

                    data.totalReturned =
                            resultSet.getInt("returned");

                    data.totalOverdue =
                            resultSet.getInt("overdue");
                }
            }
        }

        return data;
    }

    // Display the analytical report
    private void displayReport() {

        try {

            ReportData data = generateReportData();

            System.out.println("\n==========================================");
            System.out.println("       SCHOOL LABORATORY REPORT");
            System.out.println("==========================================");

            System.out.println("\nEQUIPMENT SUMMARY");
            System.out.println(
                    "Total Equipment: " + data.totalEquipment
            );

            System.out.println("\nEQUIPMENT BY CATEGORY");

            if (data.categories.isEmpty()) {
                System.out.println("No equipment records found.");
            } else {
                for (String item : data.categories) {
                    System.out.println(item);
                }
            }

            System.out.println("\nEQUIPMENT BY CONDITION");

            if (data.conditions.isEmpty()) {
                System.out.println("No equipment records found.");
            } else {
                for (String item : data.conditions) {
                    System.out.println(item);
                }
            }

            System.out.println("\nBORROWING TRANSACTION SUMMARY");

            System.out.println(
                    "Currently Borrowed: " + data.totalBorrowed
            );

            System.out.println(
                    "Returned: " + data.totalReturned
            );

            System.out.println(
                    "Overdue: " + data.totalOverdue
            );

            System.out.println("==========================================");

        } catch (SQLException e) {

            System.out.println(
                    "Unable to generate report: " + e.getMessage()
            );
        }
    }

    // Export analytical report as PDF
    private void exportPDF() {

        try {

            ReportData data = generateReportData();

            List<String> lines = new ArrayList<>();

            lines.add("SCHOOL LABORATORY EQUIPMENT TRACKING SYSTEM");
            lines.add("ANALYTICAL SUMMARY REPORT");
            lines.add("");

            lines.add("EQUIPMENT SUMMARY");
            lines.add("Total Equipment: " + data.totalEquipment);
            lines.add("");

            lines.add("EQUIPMENT BY CATEGORY");

            if (data.categories.isEmpty()) {
                lines.add("No equipment records found.");
            } else {
                lines.addAll(data.categories);
            }

            lines.add("");
            lines.add("EQUIPMENT BY CONDITION");

            if (data.conditions.isEmpty()) {
                lines.add("No equipment records found.");
            } else {
                lines.addAll(data.conditions);
            }

            lines.add("");
            lines.add("BORROWING TRANSACTION SUMMARY");
            lines.add("Currently Borrowed: " + data.totalBorrowed);
            lines.add("Returned: " + data.totalReturned);
            lines.add("Overdue: " + data.totalOverdue);

            // Create PDF document
            try (PDDocument document = new PDDocument()) {

                PDType1Font font = new PDType1Font(
                        Standard14Fonts.FontName.HELVETICA
                );

                PDType1Font boldFont = new PDType1Font(
                        Standard14Fonts.FontName.HELVETICA_BOLD
                );

                int lineIndex = 0;

                // Create additional pages when necessary
                while (lineIndex < lines.size()) {

                    PDPage page = new PDPage();
                    document.addPage(page);

                    try (PDPageContentStream content =
                                 new PDPageContentStream(document, page)) {

                        float y = 750;

                        while (lineIndex < lines.size() && y >= 60) {

                            String line = lines.get(lineIndex);

                            boolean heading =
                                    line.equals(
                                            "SCHOOL LABORATORY EQUIPMENT TRACKING SYSTEM"
                                    )
                                            || line.equals(
                                            "ANALYTICAL SUMMARY REPORT"
                                    )
                                            || line.equals("EQUIPMENT SUMMARY")
                                            || line.equals("EQUIPMENT BY CATEGORY")
                                            || line.equals("EQUIPMENT BY CONDITION")
                                            || line.equals(
                                            "BORROWING TRANSACTION SUMMARY"
                                    );

                            content.beginText();

                            content.setFont(
                                    heading ? boldFont : font,
                                    heading ? 12 : 11
                            );

                            content.newLineAtOffset(50, y);

                            // Replace unsupported PDF font characters
                            String safeLine = makePdfSafe(line);

                            content.showText(safeLine);

                            content.endText();

                            y -= 22;
                            lineIndex++;
                        }
                    }
                }

                document.save("Laboratory_Analytical_Report.pdf");
            }

            System.out.println(
                    "\nPDF report exported successfully!"
            );

            System.out.println(
                    "File: Laboratory_Analytical_Report.pdf"
            );

        } catch (SQLException | IOException e) {

            System.out.println(
                    "PDF export failed: " + e.getMessage()
            );
        }
    }

    // Replace characters unsupported by the standard PDF font
    private String makePdfSafe(String text) {

        StringBuilder safeText = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {

            char character = text.charAt(i);

            if (character >= 32 && character <= 126) {
                safeText.append(character);
            } else {
                safeText.append("?");
            }
        }

        return safeText.toString();
    }
}
