# 📚 BookLoan API

A clean and lightweight RESTful API built with **ASP.NET Core** for managing a book loan system. The API allows users to manage books, borrowers, and loan records through well-structured endpoints while following modern development practices.

---

## ✨ Features

* 📖 Manage books (Create, Read, Update, Delete)
* 👤 Manage borrowers
* 🔄 Track book loans and returns
* ✅ RESTful API architecture
* 🗄️ Database integration with Entity Framework Core
* 📋 Swagger/OpenAPI documentation
* 🧩 Clean and maintainable project structure

---

## 🛠️ Built With

* **ASP.NET Core**
* **C#**
* **Entity Framework Core**
* **SQL Server**
* **Swagger / OpenAPI**

---

## 🚀 Getting Started

### Prerequisites

Before running the project, ensure you have installed:

* .NET SDK (latest supported version)
* SQL Server
* Visual Studio 2022 or Visual Studio Code

---

### Installation

1. Clone the repository

```bash
git clone https://github.com/prettyg1rl19/BookLoan_API.git
```

2. Navigate to the project directory

```bash
cd BookLoan_API
```

3. Restore dependencies

```bash
dotnet restore
```

4. Update the connection string in **appsettings.json** if necessary.

5. Apply database migrations

```bash
dotnet ef database update
```

6. Run the application

```bash
dotnet run
```

---

## 📖 API Documentation

Once the application is running, Swagger can be accessed at:

```
https://localhost:{port}/swagger
```

or

```
http://localhost:{port}/swagger
```

Swagger provides interactive documentation where every endpoint can be tested directly from the browser.

---

## 📂 Project Structure

```
BookLoan_API
│
├── Controllers/      # API endpoints
├── Models/           # Entity models
├── Data/             # Database context
├── Migrations/       # Entity Framework migrations
├── Properties/
├── appsettings.json
└── Program.cs
```

---

## 📌 Example Workflow

1. Add a new book.
2. Register a borrower.
3. Create a loan for the selected book.
4. Mark the loan as returned.
5. Retrieve loan history through the API.

---

## 🎯 Future Improvements

* 🔐 JWT Authentication & Authorization
* 🔍 Search and filtering
* 📄 Pagination
* 📅 Loan due-date reminders
* 📊 Reporting endpoints
* 🧪 Unit and integration tests

---

## 👩‍💻 Author

**Moonlite**

GitHub: https://github.com/prettyg1rl19

---

## 📜 License

This project is intended for educational purposes and portfolio demonstration.
