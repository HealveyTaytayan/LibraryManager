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
}