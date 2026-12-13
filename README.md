# Personal Library Manager

**Name:** Healvey Taytayan

**Year & Section:** BSIT-2 G8

## Description

A desktop application built in Java Swing that lets a user manage a personal collection of books and magazines. Built in IntelliJ IDEA with Git and GitHub used throughout development.

## Features

* **Collection Display:** View all items in a table (`ID`, `Title`, `Author`, `Year`, `Genre`, `Issue`, `Status`)
* **Add Items:** Add books using a form (`JTextField` inputs and a genre `JComboBox`) and magazines with an issue number
* **Edit & Delete:** Edit and update the selected row, or delete the selected row with a `JOptionPane` confirmation dialog
* **Search & Filter:** Filter items by title or author, with a Show All / Clear button to reset the view
* **Borrow & Return:** Toggle availability and record the borrower's name using `JOptionPane` input dialogs
* **Input Validation:** Title and author cannot be empty, and the year must be a whole number between 1450 and the current year; errors appear in dialogs so the app never crashes on bad input
* **Item Details View:** Double-click any row to inspect the item's full details

## How to Run

1. Install **JDK 17** or newer (e.g., Eclipse Temurin).
2. Clone this repository:
   ```
   git clone https://github.com/HealveyTaytayan/LibraryManager.git
   ```
3. Open the `LibraryManager` folder in **IntelliJ IDEA**.
4. Navigate to `src/com/library/Main.java` and click the green **Run** icon next to `main`.

## Project Structure

```
LibraryManager/
  src/com/library/
    Main.java
    model/
      LibraryItem.java   (abstract class)
      Borrowable.java    (interface)
      Book.java
      Magazine.java
    service/
      Library.java       (manages the ArrayList)
    ui/
      MainFrame.java     (main window)
  docs/
    screenshot.png
    uml.png
  .gitignore
  README.md
```

## Application Screenshot

![Screenshot of the running app](docs/screenshot.png)

## UML Class Diagram

![UML class diagram](docs/uml.png)

## Reflection

The hardest part of this project was jumping into Java Swing with zero prior GUI experience. Before this, all my Java work was strictly console-based, so building an entire desktop interface by hand without a drag-and-drop designer felt overwhelming at first. Figuring out how layout managers interact, like combining `BorderLayout` for the main frame, `GridLayout` for the input form, and `FlowLayout` for the action buttons, took a lot of trial and error. Getting `DefaultTableModel` to sync cleanly with my underlying list without causing index mismatches when rows were filtered or deleted was another tricky hurdle.

Even though I already had experience using GitHub in collaborative projects, setting up a repository completely from scratch on my own taught me a different kind of discipline. Instead of worrying about merge conflicts with teammates, I focused on pacing my own milestones, writing a clean `.gitignore` so IntelliJ build files stayed out of the repo, and using small, frequent commits as safety nets whenever a UI experiment broke.

Building this connected all the OOP concepts we studied into one working system:

* **Abstraction:** `LibraryItem` serves as the abstract base class holding shared attributes like `id`, `title`, and `year`, along with the abstract `getDetails()` method.
* **Inheritance:** `Book` and `Magazine` both extend `LibraryItem`, adding their own specific fields (`author` and `genre` for books, `issueNumber` for magazines).
* **Encapsulation:** All fields are kept private, and my constructors and setters validate inputs (such as rejecting blank titles or years outside 1450 to 2026) before throwing exceptions that the GUI catches with `JOptionPane` dialogs.
* **Polymorphism:** Double-clicking any row calls `getDetails()` through a `LibraryItem` reference, automatically running the right subclass version.
* **Interface:** `Borrowable` defines `borrow()`, `returnItem()`, and `isBorrowed()`, keeping borrowing behavior consistent across items while `Library` manages the `ArrayList` separately from `MainFrame`.