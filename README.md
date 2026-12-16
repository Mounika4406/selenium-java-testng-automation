# 🧪 E-Commerce Website Automation Testing

<p align="center">
  <b>A beginner-level UI Automation Testing project using Selenium WebDriver, Java and TestNG.</b>
</p>

<p align="center">
  ![Java](https://img.shields.io/badge/Java-22-orange?style=flat-square&logo=openjdk)
  ![Selenium](https://img.shields.io/badge/Selenium-4.54-green?style=flat-square&logo=selenium)
  ![TestNG](https://img.shields.io/badge/TestNG-7.11-red?style=flat-square)
  ![Maven](https://img.shields.io/badge/Maven-Build-blue?style=flat-square&logo=apachemaven)
  ![Status](https://img.shields.io/badge/Status-In%20Progress-yellow?style=flat-square)
</p>

---

## 📌 About the Project

This project is a basic demonstration of web application automation testing on **[SauceDemo](https://www.saucedemo.com/)**, an e-commerce practice website.

The project uses Selenium WebDriver with Java to automate user interactions and TestNG to organize and execute test cases.

It focuses on understanding practical automation testing concepts, validating application functionality and exploring different user workflows.

**This is an ongoing learning project.** The current implementation covers fundamental e-commerce testing scenarios, with additional improvements planned as I continue learning automation testing.

## 🎯 Current Testing Modules

| Module | Testing Coverage |
|---|---|
| 🔐 Login | Login validation, invalid login and session handling |
| 🛍️ Products | Product names, prices, descriptions and images |
| ↕️ Sorting | Product sorting by name and price |
| 🛒 Shopping Cart | Add, remove and verify cart items |
| 💳 Checkout | Form validation, order summary and purchase flow |
| 🚪 Logout | Logout functionality and session validation |
| 🔄 User Flow | End-to-end purchase workflow |

## 🛠️ Technologies Used

| Technology | Usage |
|---|---|
| Java 22 | Programming language |
| Selenium WebDriver 4.54.0 | Browser automation |
| TestNG 7.11.0 | Test execution and assertions |
| Maven | Dependency management |
| WebDriverManager | Browser driver management |
| Apache POI | Excel-related dependency |
| IntelliJ IDEA | Development environment |
| Git & GitHub | Version control |

## 🏗️ Project Structure

```text
Project1/
│
├── src/
│   │
│   ├── main/
│   │   └── java/
│   │       ├── Base/
│   │       │   └── BaseClass.java
│   │       │
│   │       └── Pages/
│   │           ├── LoginPage.java
│   │           ├── ProductsPage.java
│   │           ├── AddToCartPage.java
│   │           └── CheckoutPage.java
│   │
│   └── test/
│       └── java/
│           └── Tests/
│               ├── TestData.java
│               ├── LoginAdvancedTest.java
│               ├── ProductsTest.java
│               ├── CartTest.java
│               ├── CheckoutFlowTest.java
│               ├── LogoutSessionTest.java
│               └── UserFlowTest.java
│
├── pom.xml
├── testng.xml
├── .gitignore
└── README.md
```

## ⚙️ Framework Overview

- **BaseClass:** Handles browser initialization, navigation, explicit waits and browser teardown.
- **Page Classes:** Maintain page locators and reusable methods for interacting with application elements.
- **Test Classes:** Contain automation test scenarios for different application functionalities.
- **testng.xml:** Defines the TestNG suite, browser parameter and test execution configuration.
- **pom.xml:** Manages project dependencies and Maven test execution.

## ▶️ Running the Project

### Prerequisites

- Java JDK 22
- IntelliJ IDEA
- Maven
- Google Chrome

### Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/YOUR_REPOSITORY.git
```

### Open in IntelliJ IDEA

1. Open the cloned project.
2. Allow Maven to load dependencies.
3. Check the TestNG configuration.
4. Run the test suite using `testng.xml`.

### Maven Execution

```bash
mvn clean test
```

## 📚 What I Am Learning

Through this project, I am gaining practical experience with:

- Selenium WebDriver fundamentals.
- Browser and web element interactions.
- Locators and explicit waits.
- TestNG annotations and assertions.
- Page Object Model concepts.
- Functional test scenario design.
- Handling browser sessions.
- Git and GitHub version control.

## 🚀 Future Improvements

As the project evolves, I plan to explore:

- Improving Page Object Model implementation.
- Data-driven testing.
- Reusable test utilities.
- Test execution reports.
- Screenshot capture on test failures.
- Cross-browser testing.
- Continuous Integration using Jenkins.

---

<p align="center">
  <b>Learning by building. Improving through testing. 🚀</b>
</p>

<p align="center">
  <i>A practical step in my journey towards becoming a Software Test Automation Engineer.</i>
</p>
