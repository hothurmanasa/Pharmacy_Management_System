# Pharmacy Medicine Management System

A web application for maintaining the medicine records of a pharmacy. For every medicine it stores the name, manufacturer, price, stock quantity and expiry date. The pharmacist (admin) can add, edit and delete medicines, while other registered users can only view them.

The project is built with Java Servlets, JSP, JSTL, JDBC and MySQL, and runs on Apache Tomcat 9.


## Contents

1. [Overview](#1-overview)
2. [Features](#2-features)
3. [Admin and user roles](#3-admin-and-user-roles)
4. [Technologies used](#4-technologies-used)
5. [Project architecture](#5-project-architecture)
6. [Project structure](#6-project-structure)
7. [Pages and URLs](#7-pages-and-urls)
8. [Database](#8-database)
9. [Validation rules](#9-validation-rules)
10. [Security](#10-security)
11. [Setup](#11-setup)
12. [Login details](#12-login-details)
13. [Common problems](#13-common-problems)


## 1. Overview

A pharmacy has to keep track of many medicines, and it is important to know which ones are running low or are about to expire. This project replaces a paper register with a small web application.

There are two kinds of login:

- The admin manages the medicine records.
- A user can register, log in and look at the records, but cannot change anything.

Each of them gets a separate dashboard after logging in.


## 2. Features

- Register and login with email and password
- Login is accepted only when the email is in a valid format
- Separate dashboards for admin and user
- Add, view, edit and delete medicines (admin only)
- Read-only medicine list with search (user)
- Status shown for every medicine: OK, Low stock, Expiring soon or Expired
- Dashboard counts for total, low stock, expiring soon and expired medicines
- "Needs Attention" list on the admin dashboard
- Search box to filter medicines by name or manufacturer
- The same medicine from the same manufacturer cannot be added twice
- Logout and automatic session timeout


## 3. Admin and user roles

The role is decided by the email address used to log in.

                        Admin                     User
    Email               admin@pharmacy.demo       any other email, e.g. name@gmail.com
    Account created by  AdminBootstrap or SQL     Register page
    Dashboard           /medicines/dashboard      /medicines/user-dashboard
    View medicines      Yes                       Yes
    Search              Yes                       Yes
    Add medicine        Yes                       No
    Edit medicine       Yes                       No
    Delete medicine     Yes                       No

The restriction for users is applied on the server as well, not only in the page. If a user opens an admin URL directly, an "Access denied" page (HTTP 403) is shown. The admin email cannot be used on the Register page.


## 4. Technologies used

    Language          Java 17
    Web layer         Servlet 4.0, JSP, JSTL 1.2
    Database access   JDBC with PreparedStatement
    Database          MySQL
    Server            Apache Tomcat 9
    Front end         HTML, CSS, a small amount of JavaScript (search)
    IDE               Eclipse (Dynamic Web Project)

The required jar files (jstl-1.2.jar and mysql-connector-j-9.7.0.jar) are already in WEB-INF/lib.


## 5. Project architecture

The code is divided into layers. Each layer has one job and talks only to the layer below it.

    Browser
       |
    Filter        AuthenticationFilter     stops requests from users who are not logged in
       |
    Controller    Servlets                 receive the request and choose the page to show
       |
    Service       business rules           validates the data
       |
    DAO           JDBC                     runs the SQL queries
       |
    MySQL         pharmacy_db

The result goes back up the same way and is displayed by the JSP pages in WEB-INF/views.

Example: when the admin adds a medicine, the form is submitted to MedicineServlet (POST /medicines/create). The servlet checks that the logged-in user is the admin, MedicineService validates the values, MedicineDao inserts the row, and the browser is redirected to the medicine list.


## 6. Project structure

    Pharmacy_Medicine_Management
    |
    |-- db
    |   `-- schema.sql                      database, tables, sample data, admin account
    |
    |-- src/main/java/com/pharmacy
    |   |-- model
    |   |   |-- Medicine.java               medicine data and status checks
    |   |   `-- User.java                   user data
    |   |-- dao
    |   |   |-- MedicineDao.java
    |   |   |-- MedicineDaoImpl.java
    |   |   |-- UserDao.java
    |   |   `-- UserDaoImpl.java
    |   |-- service
    |   |   |-- MedicineService.java
    |   |   |-- MedicineServiceImpl.java
    |   |   `-- AuthService.java            login and register rules
    |   |-- controller
    |   |   |-- LoginServlet.java           /login
    |   |   |-- RegisterServlet.java        /register
    |   |   |-- LogoutServlet.java          /logout
    |   |   `-- MedicineServlet.java        /medicines/*
    |   |-- filter
    |   |   `-- AuthenticationFilter.java   login check for /medicines/*
    |   |-- util
    |   |   |-- DBConnection.java           MySQL connection
    |   |   |-- PasswordUtil.java           SHA-256 hashing
    |   |   |-- ValidationUtil.java         email and name checks
    |   |   `-- RoleUtil.java               admin or user, chosen from the email
    |   |-- exceptions
    |   |   |-- MedicineException.java
    |   |   |-- MedicineNotFoundException.java
    |   |   |-- DuplicateMedicineException.java
    |   |   |-- DuplicateEmailException.java
    |   |   `-- InvalidCredentialsException.java
    |   `-- bootstrap
    |       `-- AdminBootstrap.java         creates the admin account (run once)
    |
    `-- src/main/webapp
        |-- index.jsp                       home page
        |-- login.jsp
        |-- register.jsp
        |-- CSS
        |   `-- styles.css                  stylesheet used by every page
        `-- WEB-INF
            |-- web.xml                     welcome page, session timeout
            |-- lib                         jstl and mysql jar files
            `-- views
                |-- dashboard.jsp           admin dashboard
                |-- user-dashboard.jsp      user dashboard
                |-- sidebar.jsp             left menu used by list and form pages
                |-- medicine-list.jsp       medicine table
                |-- medicine-form.jsp       add and edit form
                `-- error.jsp               error and access denied page

The JSP files inside WEB-INF/views cannot be opened directly from the browser. They are reached only through a servlet.


## 7. Pages and URLs

The base address is http://localhost:8080/Pharmacy_Medicine_Management

    URL                          Method      Who can use it     Purpose
    /                            GET         everyone           home page
    /register                    GET, POST   everyone           create a user account
    /login                       GET, POST   everyone           log in
    /logout                      POST        logged in          log out
    /medicines/dashboard         GET         admin              admin dashboard
    /medicines/user-dashboard    GET         user               user dashboard
    /medicines/list              GET         admin, user        medicine table
    /medicines/new               GET         admin              add form
    /medicines/edit?id=          GET         admin              edit form
    /medicines/create            POST        admin              save new medicine
    /medicines/update            POST        admin              save changes
    /medicines/delete            POST        admin              delete medicine


## 8. Database

Database name: pharmacy_db

Table users

    id          INT, primary key, auto increment
    fullname    VARCHAR(100)
    email       VARCHAR(100), unique
    password    VARCHAR(64), SHA-256 hash
    role        VARCHAR(20), ADMIN or USER, default USER

Table medicines

    id              INT, primary key, auto increment
    name            VARCHAR(120)
    manufacturer    VARCHAR(120)
    price           DECIMAL(10,2), must be greater than 0
    stock_quantity  INT, must be 0 or more
    expiry_date     DATE

The combination of name and manufacturer is unique.


## 9. Validation rules

Every rule is checked in the browser and again on the server.

Login
- Email must be in a valid format, for example name@example.com
- Password must not be empty
- The email and password must match a registered account

Registration
- Full name: 3 to 60 characters; letters, spaces and . ' - only
- Email: valid format, not already registered, and not the admin email
- Password: at least 8 characters
- Confirm password must match

Medicine
- Name: at least 2 characters
- Manufacturer: at least 2 characters
- Price: greater than 0
- Stock quantity: 0 or more
- Expiry date: required

Status of a medicine

    OK              stock is 10 or more and expiry is not close
    Low stock       fewer than 10 units
    Expiring soon   expires within the next 30 days
    Expired         expiry date is already past


## 10. Security

- Passwords are stored as SHA-256 hashes, never as plain text.
- All SQL uses PreparedStatement, which prevents SQL injection.
- Output is escaped with c:out, which prevents script injection (XSS).
- A new session is created at login, and sessions expire after 20 minutes.
- Every /medicines/* page requires a logged-in session.
- Add, edit and delete are checked for the admin role on the server.
- Create, update, delete and logout use POST requests only.


## 11. Setup

Requirements: JDK 17, Eclipse IDE for Enterprise Java, Apache Tomcat 9, MySQL Server.

1. Open MySQL Workbench and run db/schema.sql. This creates pharmacy_db, the tables, five sample medicines and the admin account.
2. Open src/main/java/com/pharmacy/util/DBConnection.java and set your own MySQL username and password.
3. If the admin account was not created by schema.sql, run com.pharmacy.bootstrap.AdminBootstrap once (Run As > Java Application).
4. In Eclipse, choose File > Import > Existing Projects into Workspace and select the project folder.
5. Make sure the project uses Tomcat 9 and Java 17.
6. Right-click the project and choose Run As > Run on Server.
7. Open http://localhost:8080/Pharmacy_Medicine_Management/ in the browser.


## 12. Login details

    Admin    admin@pharmacy.demo        Admin@123
    User     register with any other email, for example name@gmail.com

The admin password is for demonstration only and should be changed in a real deployment.


## 13. Common problems

Page appears without styling
    Check that the stylesheet is at src/main/webapp/CSS/styles.css and the folder name is CSS. Clean the project and restart Tomcat.

Cannot connect to MySQL
    Check that MySQL is running and that the username and password in DBConnection.java are correct.

A Gmail user lands on the admin dashboard
    Run the role update statements in db/schema.sql, restart Tomcat, then log out and log in again.

Add or Edit buttons are visible to a user
    The role is read at login. Log out and log in again with a non-admin email.

Java changes are not showing
    In Eclipse use Project > Clean and restart the server.

HTTP 404 on every page
    Use the correct context path in the address: /Pharmacy_Medicine_Management
