package com.library.model;

public class Magazine extends LibraryItem {
    private int issueNumber;

    public Magazine(int id, String title, int year, int issueNumber) {
        super(id, title, year);
        setIssueNumber(issueNumber);
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be greater than 0.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String getDetails() {
        String status = isBorrowed() ? "Borrowed by " + getBorrowerName() : "Available";
        return "Type: Magazine\n"
                + "ID: " + getId() + "\n"
                + "Title: " + getTitle() + "\n"
                + "Issue #: " + issueNumber + "\n"
                + "Year: " + getYear() + "\n"
                + "Status: " + status;
    }

    @Override
    public String toString() {
        return getTitle() + " - Issue #" + issueNumber + " (" + getYear() + ")";
    }
}