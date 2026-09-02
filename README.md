# 📱 BudgetMate Plus - Mobile Financial Management App

**BudgetMate Plus** is a native Android application built with **Kotlin** and **Jetpack Compose** designed for simple, fast, and reactive personal finance tracking. It allows users to manage transactions, organize expenses by categories, set monthly budget limits, and track savings goals with a clean, modern Material 3 interface.

Developed as a capstone project for the **Full Stack Engineering** program at **EIDIA (École d’Ingénierie Digitale et d’Intelligence Artificielle)**, **Université Euromed de Fès (UEMF)** for the 2025–2026 academic year.

---

## 📄 Project Overview

* **Institution:** Université Euromed de Fès (UEMF)
* **School:** EIDIA (École d’Ingénierie Digitale et d’Intelligence Artificielle)
* **Program:** Full Stack Engineering
* **Authors:** 
  * Aya ET-TOUIL
  * Zineb BENNANI GABSI
* **Academic Supervisor:** Pr. Noureddine ENNAHNAHI
* **Defense Date:** May 19, 2026

---

## ✨ Key Features

### 1. 📊 Financial Dashboard
* Real-time financial summary: **Total Income**, **Total Expenses**, and **Current Balance**.
* Quick breakdown of monthly budgets and overall active savings goals.

### 2. 💸 Transaction Management
* Log income and expenses with titles, amounts, dates, notes, and category tags.
* Full CRUD support (Create, Read, Update, Delete).
* Search, filter, and sort transactions seamlessly.

### 3. 🎯 Monthly Budget Planning
* Set category-specific monthly spending limits.
* Real-time progress bar showing remaining budget vs. spent amount.
* Visual alerts when spending exceeds defined limits.

### 4. 🏷️ Category Customization
* Manage custom expense/income categories.
* Personalize categories using custom **hex colors** and **emojis**.

### 5. 🐖 Savings Goals Tracking
* Set financial targets with strict deadlines.
* Track step-by-step progress towards completion.

---

## 🏗️ Architecture & Technology Stack

The application strictly follows modern Android development best practices using **Clean Architecture** and the **MVVM (Model-View-ViewModel)** design pattern.

```text
                  ┌──────────────────────────────────────────────┐
                  │              PRESENTATION LAYER             │
                  │   Jetpack Compose Screens & Navigation Host │
                  └──────────────────────┬───────────────────────┘
                                         │ events / state
                                         ▼
                  ┌──────────────────────────────────────────────┐
                  │                 VIEW MODEL                   │
                  │      StateFlow + UI State Management        │
                  └──────────────────────┬───────────────────────┘
                                         │ Flow
                                         ▼
                  ┌──────────────────────────────────────────────┐
                  │                 DOMAIN LAYER                 │
                  │        Repositories & Business Models        │
                  └──────────────────────┬───────────────────────┘
                                         │ queries
                                         ▼
                  ┌──────────────────────────────────────────────┐
                  │                  DATA LAYER                  │
                  │          Room Database + DAOs (KSP)          │
                  └──────────────────────────────────────────────┘
```

### 🛠️ Tech Stack & Dependencies

* **Language:** Kotlin
* **UI Framework:** Jetpack Compose + Material 3
* **Architecture Pattern:** MVVM (Model-View-ViewModel)
* **Database:** Room (Local SQLite ORM)
* **Dependency Injection:** Hilt (Dagger Hilt)
* **Asynchrony & Reactive Data:** Kotlin Coroutines + Flow / StateFlow
* **Navigation:** Navigation Compose
* **Code Processing:** KSP (Kotlin Symbol Processing)

### ⚙️ System Specifications

| Specification | Value |
| :--- | :--- |
| **Compile SDK** | 34 |
| **Min SDK** | 26 (Android 8.0 Oreo) |
| **Java Version** | 17 |
| **Gradle AGP** | Recent stable distribution |

---

## 🗄️ Database Schema (Room)

The local persistence layer consists of four core entities:

```text
┌─────────────────────┐          ┌─────────────────────┐
│   CategoryEntity    │ 1─────n  │  TransactionEntity  │
├─────────────────────┤          ├─────────────────────┤
│ id (PK)             │          │ id (PK)             │
│ name                │          │ title               │
│ colorHex            │          │ amount              │
│ emoji               │          │ type (IN/OUT)       │
└──────────┬──────────┘          │ categoryId (FK)     │
           │                     │ date                │
           │ 1                   │ note                │
           │                     └─────────────────────┘
           │ n
┌──────────┴──────────┐          ┌─────────────────────┐
│    BudgetEntity     │          │  SavingsGoalEntity  │
├─────────────────────┤          ├─────────────────────┤
│ id (PK)             │          │ id (PK)             │
│ categoryId (FK)     │          │ title               │
│ monthYear (MM-YYYY) │          │ targetAmount        │
│ limitAmount         │          │ savedAmount         │
└─────────────────────┘          │ deadline            │
                                 │ isCompleted         │
                                 └─────────────────────┘
```

---

## 📱 Core Screens & Navigation Routes

* **`DashboardScreen`** - Overview of balance, top expenses, and active goals.
* **`TransactionListScreen`** - Filterable and searchable list of all transactions.
* **`TransactionDetailScreen`** - Detailed view of a single transaction.
* **`AddEditTransactionScreen`** - Form interface for creating or updating operations.
* **`BudgetScreen`** - Monthly limits and spending progress bars.
* **`CategoryScreen`** - Management for custom category creation/deletion.
* **`SavingGoalScreen`** - Interface to view, add, and deposit into savings targets.

---

## 🛠️ Setup & Installation

### Prerequisites
* **Android Studio** (Hedgehog | Jellyfish or newer recommended)
* **Android SDK 34** installed
* **JDK 17** configured in Android Studio

### Installation Steps

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/BudgetMate-Plus.git
   cd BudgetMate-Plus
   ```

2. **Open in Android Studio:**
   Launch Android Studio, select **Open**, and browse to the cloned folder.

3. **Sync Gradle:**
   Allow Gradle to download all required dependencies automatically.

4. **Run the application:**
   Select an Android Virtual Device (AVD with API 26+) or a physical device with USB debugging enabled, then click **Run** (`Shift + F10`).

> 💡 **Note:** On first launch, the app auto-populates the local database with pre-configured demo categories and transactions for instant testing.

---

## 👥 Team & Task Distribution

Organized using GitHub issues, feature branching, and pull requests:

| Developer | Core Responsibilities |
| :--- | :--- |
| **Aya ET-TOUIL** | Jetpack Compose UI (Screens, custom components), Navigation Compose routing, Material 3 design and theming. |
| **Zineb BENNANI GABSI** | Data Layer implementation (Room DB, DAOs, Repositories), Hilt Dependency Injection setup, ViewModels with StateFlow. |
| **Joint Contributions** | Manual end-to-end testing, integration debugging, and technical documentation/report writing. |

---

## 🔮 Future Roadmap

* ☁️ Cloud synchronization and backup across devices.
* 📊 Advanced interactive analytics charts (Line & Pie charts).
* 📄 Data export to CSV and PDF reports.
* 🔔 Smart push notifications for budget limit warnings and savings milestones.

---

## 📜 License

This project was developed for educational purposes as part of the Full Stack Engineering curriculum at **Université Euromed de Fès (UEMF)**.
