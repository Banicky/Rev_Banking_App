# Project 1 Banking App
Authors: Xing-Wei and Ronny

#### The application purpose
The purpose of this application is to allow customers to register and manage bank accounts, deposit and withdraw money, transfer money between accounts, and review transaction history. Bank employees can log in, assist customers with account operations, and record notes and activity logs on customer accounts.

#### Features (customer and employee)
Customers are able to do the following:
- Update all their profile info (first name, last name, email, password)
- Open a checking account
- Open a savings accounts
- View all accounts that they have opened
- Deposity money into an account
- Withdraw money from an account
- Transfer money from one account to another (Ex. from checking to saving)
- View all transaction history of any account
- Logout of their customer account

Employees are able to do the following:
- Search a customer and perform all sorts of actions on their accounts
such as viewing transaction history, wire transfers, freeze and unfreeze accounts,
marking them as suspicious etc...
- Search all notes relating to a single customer account or search notes across
all customer accounts
- Logout of employee account


#### Technologies used
Java, Maven, MongoDB, PostgreSQL, JDBC, JUnit

#### Project architecture
- App.java is the main entry-point of the application
- Presentation.java branches off into the EmployeeMenu or CustomerMenu depending on
which option you chose to login as
- Each "menu" class has a set of methods which interacts with the service layer
- All service layers handle the business logic, they call methods from DAOs
- DAOs contain a set of methods which handle the actual db querying code
- Models map cleanly to sql tables or mongodb documents

#### PostgreSQL database design (with schema or ER diagram)
![alt text](image.png)

#### MongoDB database design (collections, sample documents, indexes)
More info in MongoDBSchemaInitializer.java
![alt text](image-1.png)


#### Why each type of data is stored in the database it is
Bank accounts, customers, employees and transactions are all stored in the postgresql database
because they contain information that are related to one another. Bank accounts are
linked to each individual customer. Each bank account contains a history of its own transactions.
Employees don't need to store too much info but they perform a lot of actions of banks accounts,
customers and transactions tables so it'd make sense to make a separate table for them. 

MongoDB mainly stores notes and it works well because notes tend to have a variety of different
fields depending on how an employee queries them. Some notes will have tags, some will have
related_transaction_id, others may have neither. So a database that allows for a flexible schema
such as MongoDB made sense.


#### How cross-database references and consistency are handled
I was able to maintain consistency by implementing helper methods inside the DAO implementation
classes which essentially mapped data queried from the database, into a model that I defined.


#### Configuration process
The configurations were largely implemented by my teammate who designed the environment variables
and database connection classes which made it quick and easy for me to just use the class's
static methods while abstracting the implementation details of them.


#### How employee accounts are created or seeded
The employee accounts were seeded with the contents of the file named "SeedEmployees.sql".
I simply pasted the sql statements inside pgadmin to populate the employees table. For each
employee, I made sure to pass an arbitrary password into my PasswordHasher.java so that
the hashed password it produced can be checked when the program is running.


#### Setup and run instructions (including starting both databases)
Run App.java via mvn compile exec:java "-Dexec.mainClass=com.banking.app.App"
Both my postgresql and mongo databases are ran as separate docker containers
- docker run -d --name postgres -e POSTGRES_PASSWORD=<your-password> -p 5434:5432 -v pgdata:/var/lib/postgresql/data postgres:16
- docker run -d --name bank-mongo -p 27017:27017 -v bank-mongo-data:/data/db mongo:7


#### DAO implementation
DAO design of my project involves a set of models, DAO interfaces, and DAO classes that implements
the DAO interfaces

#### Known limitations
I haven't provided a clean way to exit out of a prompt, usually the user would
have to just provide an invalid response (or just press enter) multiple times to leave the user input prompts so the QOL on that can be improved

The codebase is not the most organized, there is quite a bit of code that can be modularized 
into more reusable components rather than rewriting the same code in multiple places

Exception handling is sufficient but I find myself letting exceptions propagate up to
the presentation layer and just catching a generic Exception which gets the job done
but the better practice would be to catch more specific exception types

