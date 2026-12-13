package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

public class MainFrame extends JFrame {
    private Library library;
    private ArrayList<Integer> displayedIds;

    private JComboBox<String> cmbType;
    private JTextField txtTitle;
    private JTextField txtAuthor;
    private JTextField txtYear;
    private JComboBox<String> cmbGenre;
    private JTextField txtIssue;
    private JTextField txtSearch;

    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnBorrow;
    private JButton btnSearch;
    private JButton btnClear;

    private JTable tblItems;
    private DefaultTableModel tableModel;

    public MainFrame() {
        library = new Library();
        displayedIds = new ArrayList<>();

        setTitle("Personal Library Manager");
        setSize(850, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel formPanel = new JPanel(new GridLayout(3, 4, 8, 8));

        cmbType = new JComboBox<>(new String[]{"Book", "Magazine"});
        txtTitle = new JTextField();
        txtAuthor = new JTextField();
        txtYear = new JTextField();
        cmbGenre = new JComboBox<>(new String[]{
                "Fiction", "Non-Fiction", "Sci-Fi", "Fantasy", "Technology", "History", "Biography", "Other"
        });
        txtIssue = new JTextField();
        txtIssue.setEnabled(false);

        formPanel.add(new JLabel("Item Type:"));
        formPanel.add(cmbType);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(txtTitle);

        formPanel.add(new JLabel("Author:"));
        formPanel.add(txtAuthor);
        formPanel.add(new JLabel("Year:"));
        formPanel.add(txtYear);

        formPanel.add(new JLabel("Genre:"));
        formPanel.add(cmbGenre);
        formPanel.add(new JLabel("Issue # (Magazine):"));
        formPanel.add(txtIssue);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        txtSearch = new JTextField(25);
        btnSearch = new JButton("Search");
        btnClear = new JButton("Clear");

        searchPanel.add(new JLabel("Search (Title / Author):"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnClear);

        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"Title", "Author", "Year", "Genre", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblItems = new JTable(tableModel);
        tblItems.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblItems.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(tblItems);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        btnAdd = new JButton("Add Item");
        btnEdit = new JButton("Edit Selected");
        btnDelete = new JButton("Delete Selected");
        btnBorrow = new JButton("Borrow / Return");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnBorrow);
        add(buttonPanel, BorderLayout.SOUTH);

        cmbType.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String selected = (String) cmbType.getSelectedItem();
                if ("Book".equals(selected)) {
                    txtAuthor.setEnabled(true);
                    cmbGenre.setEnabled(true);
                    txtIssue.setEnabled(false);
                    txtIssue.setText("");
                } else {
                    txtAuthor.setEnabled(false);
                    cmbGenre.setEnabled(false);
                    txtAuthor.setText("");
                    txtIssue.setEnabled(true);
                }
            }
        });

        btnAdd.addActionListener(e -> addItem());
        btnEdit.addActionListener(e -> editItem());
        btnDelete.addActionListener(e -> deleteItem());
        btnBorrow.addActionListener(e -> toggleBorrowReturn());
        btnSearch.addActionListener(e -> searchItems());
        btnClear.addActionListener(e -> {
            txtSearch.setText("");
            clearForm();
            refreshTable(library.getAll());
        });

        tblItems.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedRowToForm();
            }
        });

        tblItems.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblItems.getSelectedRow() != -1) {
                    int row = tblItems.getSelectedRow();
                    int id = displayedIds.get(row);
                    LibraryItem item = library.findById(id);
                    if (item != null) {
                        JOptionPane.showMessageDialog(
                                MainFrame.this,
                                item.getDetails(),
                                "Details",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                }
            }
        });

        refreshTable(library.getAll());
    }

    private void refreshTable(ArrayList<LibraryItem> list) {
        tableModel.setRowCount(0);
        displayedIds.clear();

        for (int i = 0; i < list.size(); i++) {
            LibraryItem item = list.get(i);
            displayedIds.add(item.getId());

            String status = "Available";
            if (item.isBorrowed()) {
                status = "Borrowed (" + item.getBorrowerName() + ")";
            }

            if (item instanceof Book) {
                Book b = (Book) item;
                Object[] row = {b.getTitle(), b.getAuthor(), b.getYear(), b.getGenre(), status};
                tableModel.addRow(row);
            } else if (item instanceof Magazine) {
                Magazine m = (Magazine) item;
                Object[] row = {m.getTitle(), "-", m.getYear(), "Magazine (Issue #" + m.getIssueNumber() + ")", status};
                tableModel.addRow(row);
            }
        }
    }

    private void addItem() {
        try {
            String type = (String) cmbType.getSelectedItem();
            String title = txtTitle.getText();
            int year = Integer.parseInt(txtYear.getText().trim());

            if ("Book".equals(type)) {
                String author = txtAuthor.getText();
                String genre = (String) cmbGenre.getSelectedItem();
                Book book = new Book(library.getNextId(), title, year, author, genre);
                library.add(book);
            } else {
                int issue = Integer.parseInt(txtIssue.getText().trim());
                Magazine mag = new Magazine(library.getNextId(), title, year, issue);
                library.add(mag);
            }

            refreshTable(library.getAll());
            clearForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid number for year or issue.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void editItem() {
        int row = tblItems.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to edit first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = displayedIds.get(row);
        LibraryItem existing = library.findById(id);
        if (existing == null) {
            return;
        }

        try {
            String title = txtTitle.getText();
            int year = Integer.parseInt(txtYear.getText().trim());

            if (existing instanceof Book) {
                Book book = (Book) existing;
                String author = txtAuthor.getText();
                String genre = (String) cmbGenre.getSelectedItem();

                book.setTitle(title);
                book.setAuthor(author);
                book.setYear(year);
                book.setGenre(genre);
                library.update(book);
            } else if (existing instanceof Magazine) {
                Magazine mag = (Magazine) existing;
                int issue = Integer.parseInt(txtIssue.getText().trim());

                mag.setTitle(title);
                mag.setYear(year);
                mag.setIssueNumber(issue);
                library.update(mag);
            }

            refreshTable(library.getAll());
            clearForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid number for year or issue.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void deleteItem() {
        int row = tblItems.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to delete first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = displayedIds.get(row);
        LibraryItem item = library.findById(id);
        if (item == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete \"" + item.getTitle() + "\"?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {
            library.remove(id);
            refreshTable(library.getAll());
            clearForm();
        }
    }

    private void toggleBorrowReturn() {
        int row = tblItems.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an item first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = displayedIds.get(row);
        LibraryItem item = library.findById(id);
        if (item == null) {
            return;
        }

        if (item.isBorrowed()) {
            item.returnItem();
            JOptionPane.showMessageDialog(this, "Item returned.");
        } else {
            String borrower = JOptionPane.showInputDialog(this, "Borrower name:");
            if (borrower == null) {
                return;
            }
            try {
                item.borrow(borrower);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        refreshTable(library.getAll());
    }

    private void searchItems() {
        String keyword = txtSearch.getText();
        ArrayList<LibraryItem> matches = library.search(keyword);
        refreshTable(matches);
    }

    private void loadSelectedRowToForm() {
        int row = tblItems.getSelectedRow();
        if (row == -1 || row >= displayedIds.size()) {
            return;
        }

        LibraryItem item = library.findById(displayedIds.get(row));
        if (item == null) {
            return;
        }

        txtTitle.setText(item.getTitle());
        txtYear.setText(String.valueOf(item.getYear()));

        if (item instanceof Book) {
            Book book = (Book) item;
            cmbType.setSelectedItem("Book");
            txtAuthor.setText(book.getAuthor());
            cmbGenre.setSelectedItem(book.getGenre());
            txtIssue.setText("");
        } else if (item instanceof Magazine) {
            Magazine mag = (Magazine) item;
            cmbType.setSelectedItem("Magazine");
            txtAuthor.setText("");
            txtIssue.setText(String.valueOf(mag.getIssueNumber()));
        }
    }

    private void clearForm() {
        cmbType.setSelectedItem("Book");
        txtTitle.setText("");
        txtAuthor.setText("");
        txtYear.setText("");
        cmbGenre.setSelectedIndex(0);
        txtIssue.setText("");
        tblItems.clearSelection();
    }
}