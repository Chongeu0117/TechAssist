
# **TechnicalKnowledgeChat**

**A JavaFX-Based AI-Assisted Technical Knowledge Application**

## **1\. Introduction**

**TechnicalKnowledgeChat** is a desktop application developed using Java and JavaFX, designed to provide an interactive platform for accessing and managing technical knowledge through an AI-assisted conversational interface. The application integrates user authentication, configurable system settings, multilingual support, UI theming, and persistent data storage using lightweight file-based mechanisms.

The project demonstrates the application of modern Java desktop development practices, including structured UI design with FXML, modular controller logic, configuration management, and external API integration. It is intended primarily for academic and instructional purposes, showcasing the practical implementation of software engineering principles in a standalone desktop environment.

## **2\. Objectives**

The primary objectives of the application are to:

* Provide a user-friendly interface for querying technical knowledge via an AI-assisted chat system  
* Demonstrate JavaFX application architecture using MVC principles  
* Implement persistent user authentication and activity tracking  
* Support configurable runtime behavior through external configuration files  
* Illustrate secure and maintainable handling of third-party API integration

## **3\. Core Features**

* **User Authentication System**  
  Secure login mechanism with persistent user data storage using CSV files.  
* **AI-Assisted Knowledge Chat**  
  Integration with an external AI service to generate responses to technical queries.  
* **Configuration Management**  
  Application behavior controlled via a properties file, enabling flexible runtime configuration.  
* **Multilingual Support**  
  Language settings configurable at startup, with extensibility for additional locales.  
* **Theme Management**  
  Support for light and dark UI themes applied dynamically.  
* **Activity Logging**  
  User actions and system events logged persistently for traceability and auditing.

## **4\. Technology Stack**

| Category | Technology |
| ----- | ----- |
| Programming Language | Java (JDK 25\) |
| UI Framework | JavaFX 25 |
| UI Definition | FXML |
| Styling | CSS |
| Build Structure | Ant-based (NetBeans project format) |
| IDE | IntelliJ IDEA (recommended) |
| Data Persistence | CSV files |
| Configuration | `.properties` file |

## **5\. Application Architecture**

The application follows a modular structure consistent with the **Model–View–Controller (MVC)** pattern:

* **View Layer**  
  JavaFX FXML files defining user interface layouts.  
* **Controller Layer**  
  Java classes responsible for event handling, UI logic, and interaction flow.  
* **Service / Utility Layer**  
  Classes managing authentication, configuration loading, logging, and file I/O.  
* **Persistence Layer**  
  CSV-based storage for users and activity logs.

## **6\. Project Structure**

TechnicalKnowledgeChat/  
|  
|── src/  
|   ├── technicalknowledgechat/        \# Application entry point  
|   ├── com/techchat/controller/       \# JavaFX controllers  
|   ├── com/techchat/view/              \# FXML UI definitions  
|   ├── com/techchat/styles/            \# CSS stylesheets  
|   ├── com/techchat/resources/         \# Images and UI assets  
|   ├── config.properties               \# Application configuration  
|   ├── users.csv                       \# User authentication data  
|   └── activity\_log.csv                \# Activity logs  
|  
|── nbproject/                          \# NetBeans project metadata  
|── build.xml                           \# Ant build configuration  
|── README.md

## **7\. System Requirements**

* **Java Development Kit (JDK):** Version 25  
* **JavaFX SDK:** Version 25  
* **Operating System:** Windows 10 or later (tested)  
* **IDE:** IntelliJ IDEA 2024 or later (recommended)

## **8\. Installation and Execution**

Below is a **much shorter, clean, and professional** rewrite of **Section 8**, suitable for a report or README while still covering **IntelliJ IDEA, NetBeans, Eclipse, and an alternative method**.

## **8\. Application Setup and Execution**

### **8.1 Project Setup (All IDEs)**

1. Extract the project archive.  
2. Ensure the project root contains:  
   * `src/`  
   * `build.xml`  
   * `nbproject/`

### **8.2 IntelliJ IDEA**

1. Open **IntelliJ IDEA → File → Open** and select the project root.  
2. Set **Project SDK** to **JDK 25** and **Language Level** to **25**.  
3. Add JavaFX:  
   * **Project Structure → Libraries → Add Java**  
   * Select `javafx-sdk-25/lib`.  
4. Create an **Application** run configuration:  
   * **Main Class:** `technicalknowledgechat.TechnicalKnowledgeChat`  
   * **Working Directory:** `<project_root>/TechnicalKnowledgeChat`

**VM Options:**  
\--module-path "\<path-to-javafx\>/lib" \--add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base

* 

### **8.3 Apache NetBeans**

1. Open **NetBeans → File → Open Project** and select the project root.  
2. Ensure **JDK 25** is set as the Java platform.  
3. If required, add JavaFX libraries from `javafx-sdk-25/lib`.  
4. Click **Run** to execute the application.

### **8.4 Eclipse IDE**

1. Import the project via **File → Import → Existing Projects into Workspace**.  
2. Set the project JRE to **JDK 25**.  
3. Add JavaFX JARs from `javafx-sdk-25/lib` to the build path.  
4. Run the main class with the same JavaFX VM options used in IntelliJ.  
5. Set the **Working Directory** to the project root.

### **8.5 Command Line (Alternative)**

Advanced users may compile and run the application directly using `javac` and `java`, ensuring the JavaFX module path is specified and the working directory is set to the project root.

### **8.6 Note**

Correct configuration of the **working directory** is essential for accessing configuration files, user data, and activity logs.

## **9\. Configuration Files**

### **`config.properties`**

This file defines application-level parameters such as language, theme, and API credentials.

Example:

openai.api.key=YOUR\_API\_KEY\_HERE  
language=en  
theme=light

**Security Notice:**  
API keys should not be committed to public repositories. Environment variables are recommended for secure deployments.

## **10\. Data Persistence**

| File | Description |
| ----- | ----- |
| `users.csv` | Stores registered user credentials |
| `activity_log.csv` | Records user and system activities |

These files are created automatically at runtime if they do not already exist, provided the working directory is correctly configured.

## **11\. Known Issues and Limitations**

* File-based CSV storage is suitable for small-scale academic use but not intended for production environments.  
* External API availability is dependent on network connectivity and API key validity.  
* The application is not packaged as a standalone executable and must be run via an IDE or Java runtime.

## **12\. Intended Use**

This application is developed for **academic and educational purposes**, demonstrating desktop application development concepts, UI architecture, and external service integration using JavaFX.

## **13\. License and Usage**

This project is intended solely for educational use. Redistribution or commercial deployment requires prior authorization from the authors.


