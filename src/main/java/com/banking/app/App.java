package com.banking.app;

import java.sql.Connection;
import com.banking.app.config.MongoDBConnection;
import com.banking.app.config.MongoDBSchemaInitializer;
import com.banking.app.config.PostgresConnection;

import com.banking.app.dataAccess.CustomerDAOImpl;
import com.banking.app.dataAccess.EmployeeDAO;
import com.banking.app.dataAccess.EmployeeDaoImpl;
import com.banking.app.dataAccess.TransactionDAO;
import com.banking.app.dataAccess.TransactionDAOImpl;
import com.banking.app.dataAccess.AccountNoteDAO;
import com.banking.app.dataAccess.AccountNoteDAOImpl;
import com.banking.app.dataAccess.BankAccountDAO;
import com.banking.app.dataAccess.BankAccountDAOImpl;
import com.banking.app.dataAccess.CustomerDAO;
import com.banking.app.presentations.*;
import com.banking.app.services.BankAccountService;
import com.banking.app.services.CustomerService;
import com.banking.app.services.EmployeeService;

import io.github.cdimascio.dotenv.Dotenv;


public class App 
{
    public static void main(String[] args)
    {

        CustomerDAO customerDao = new CustomerDAOImpl();
        CustomerService customerService = new CustomerService(customerDao);

        TransactionDAO transactionDao = new TransactionDAOImpl();

        BankAccountDAO accountDao = new BankAccountDAOImpl();
        BankAccountService accountService = new BankAccountService(accountDao, transactionDao);

        AccountNoteDAO noteDao = new AccountNoteDAOImpl();

        EmployeeDAO employeeDao = new EmployeeDaoImpl();
        EmployeeService employeeService = new EmployeeService(employeeDao, customerDao, accountService, noteDao);

        Presentation presentation = new Presentation(customerService, accountService, employeeService);

        // Auto logs in as an existing customer for testing
        //
        // Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        // String devEmail = dotenv.get("DEV_LOGIN_EMAIL");
        // String devPass = dotenv.get("DEV_LOGIN_PASSWORD");
        // if (devEmail != null & devPass != null) {
        //     presentation.devLogin(devEmail, devPass);
        // }

        MongoDBSchemaInitializer.initialize();

        // Auto logs in as an existing employee for testing
        //
        // Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        // String devEmail = dotenv.get("TEST_EMPLOYEE_EMAIL");
        // String devPass = dotenv.get("TEST_EMPLOYEE_PASSWORD");
        // if (devEmail != null & devPass != null) {
        //     presentation.testEmployeeLogin(devEmail, devPass);
        // }
        
        presentation.start();

        MongoDBConnection.closeConnection();
        System.exit(0);
    }
}
