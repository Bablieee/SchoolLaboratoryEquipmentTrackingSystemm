
package com.schoollaboratory;

import com.schoollaboratory.dao.DatabaseInitializer;
import com.schoollaboratory.dao.UserDao;
import com.schoollaboratory.ui.Authentication;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {


        DatabaseInitializer databaseInitializer =
                new DatabaseInitializer();

        boolean databaseReady = databaseInitializer.initialize();


        if (!databaseReady) {

            System.out.println(
                    "Application startup cancelled because database initialization failed."
            );

            return;
        }


        UserDao userDao = new UserDao();
        Scanner scanner = new Scanner(System.in);

        try {


            Authentication authentication =
                    new Authentication(userDao, scanner);

            authentication.start();

        } finally {


            scanner.close();
        }
    }
}
