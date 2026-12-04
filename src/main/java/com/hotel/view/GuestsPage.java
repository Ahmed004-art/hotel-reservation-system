package com.hotel.view;

import com.hotel.dao.GuestDAO;
import com.hotel.model.Guest;
import com.hotel.model.Person;
import com.hotel.ui.AnimatedButton;
import com.hotel.ui.AvatarNameRenderer;
import com.hotel.ui.RoundedPanel;
import com.hotel.ui.StyledLabel;
import com.hotel.ui.Tables;
import com.hotel.ui.Toast;
import com.hotel.ui.ValidatedTextField;
import com.hotel.util.A11y;

import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Register, edit, search and remove hotel guests. */
public class GuestsPage extends BasePage {

    private static final String EMAIL_PATTERN = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private final GuestDAO guestDAO = new GuestDAO();
    private final List<Guest> guests = new ArrayList<>();
    private Guest selectedGuest;
    private String highlightName;

    // ----- form components -----
    private final ValidatedTextField nameField = new ValidatedTextField("e.g. Aminata Kamara",
            s -> s.length() >= 3, "Full name, at least 3 characters").withIcon("user");
    private final ValidatedTextField phoneField = new ValidatedTextField("e.g. +232 76 123456",
            s -> s.matches("\\+?[0-9 ]{7,16}"), "Phone number: digits and spaces, may start with +");
    private final ValidatedTextField emailField = new ValidatedTextField("optional",
            s -> s.isEmpty() || s.matches(EMAIL_PATTERN), "Email address (optional)");
    private final ValidatedTextField idField = new ValidatedTextField("National ID or passport",
            s -> s.length() >= 4, "National ID or passport number, at least 4 characters");
    private final JRadioButton male = new JRadioButton("Male");
    private final JRadioButton female = new JRadioButton("Female");
    private final ButtonGroup genderGroup = new ButtonGroup();
    private final JComboBox<String> nationalityBox;
    private final StyledLabel formTitle = new StyledLabel("Register guest", StyledLabel.Style.HEADING);
    private final AnimatedButton submit = new AnimatedButton("Register", "plus", AnimatedButton.Variant.PRIMARY);
    private final AnimatedButton update = new AnimatedButton("Update", "save", AnimatedButton.Variant.SUCCESS);
    private final AnimatedButton delete = new AnimatedButton("Delete", "trash", AnimatedButton.Variant.DANGER);
    private final AnimatedButton clear = new AnimatedButton("Clear", "eraser", AnimatedButton.Variant.GHOST);

    // ----- table -----
    private final DefaultTableModel model = Tables.readOnlyModel(
            "Guest", "Gender", "Phone", "Nationality");
    private final JTable table = Tables.create(model);
    private final JTextField searchField = searchField("Search guests by name, phone, ID...");
    private final StyledLabel countLabel = new StyledLabel(" ", StyledLabel.Style.SMALL);
    private final Timer searchDelay = new Timer(250, e -> refresh());

    public GuestsPage() {
        // ===================== FORM (GridLayout, as in the lecture example) =====================
        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.setOpaque(false);

        JLabel nameLabel = new JLabel("Full Name: ");
        JLabel phoneLabel = new JLabel("Phone: ");
        JLabel emailLabel = new JLabel("Email: ");
        JLabel idLabel = new JLabel("ID / Passport: ");

        JLabel genderLabel = new JLabel("Gender: ");
        genderGroup.add(male);
        genderGroup.add(female);

        JLabel nationalityLabel = new JLabel("Nationality: ");
        String[] nationalities = {
                "Sierra Leonean", "Guinean", "Liberian", "Nigerian", "Ghanaian", "Gambian",
                "British", "American", "Chinese", "Lebanese", "Other"
        };
        nationalityBox = new JComboBox<>(nationalities);
        nationalityBox.setEditable(true); // any nationality can be typed (inclusivity)

        panel.add(nameLabel);
        panel.add(nameField);
        panel.add(phoneLabel);
        panel.add(phoneField);
        panel.add(emailLabel);
        panel.add(emailField);
        panel.add(idLabel);
        panel.add(idField);
        panel.add(genderLabel);

        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        genderPanel.setOpaque(false);
        male.setOpaque(false);
        female.setOpaque(false);
        genderPanel.add(male);
        genderPanel.add(javax.swing.Box.createHorizontalStrut(16));
        genderPanel.add(female);

        panel.add(genderPanel);
        panel.add(nationalityLabel);
        panel.add(nationalityBox);

        // accessibility: label <-> field, Alt+key shortcuts, screen-reader descriptions
        A11y.link(nameLabel, nameField, 'F', "Guest's full name");
        A11y.link(phoneLabel, phoneField, 'P', "Guest's phone number");
        A11y.link(emailLabel, emailField, 'E', "Guest's email address, optional");
        A11y.link(idLabel, idField, 'I', "National ID or passport number");
        A11y.link(genderLabel, male, 'G', "Gender: male or female");
        A11y.link(nationalityLabel, nationalityBox, 'N', "Choose or type a nationality");
        male.setMnemonic(KeyEvent.VK_M);
        submit.setMnemonic(KeyEvent.VK_R);
        update.setMnemonic(KeyEvent.VK_U);
        delete.setMnemonic(KeyEvent.VK_D);
        clear.setMnemonic(KeyEvent.VK_C);

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setOpaque(false);
        buttons.add(submit);
        buttons.add(update);
        buttons.add(delete);
        buttons.add(clear);

        // ===================== EVENTS =====================
        submit.addActionListener(e -> {
            Guest guest = readForm();
            if (guest == null) {
                return;
            }
            runAsync(() -> guestDAO.insert(guest), id -> {
                highlightName = guest.getFullName(); // highlight the new row after reload
                JOptionPane.showMessageDialog(frame(), "Successfully Registered"
                        + "\nFull Name: " + guest.getFullName()
                        + "\nPhone: " + guest.getPhone()
                        + "\nGender: " + guest.getGender());
                clearForm();
                refresh();
            });
        });

        update.addActionListener(e -> {
            if (selectedGuest == null) {
                warn("Select a guest in the table first.");
                return;
            }
            Guest guest = readForm();
            if (guest == null) {
                return;
            }
            guest.setId(selectedGuest.getId());
            runAsync(() -> guestDAO.update(guest), ok -> {
                highlightName = guest.getFullName();
                toast(guest.getFullName() + " updated", Toast.Type.SUCCESS);
                clearForm();
                refresh();
            });
        });

        delete.addActionListener(e -> {
            if (selectedGuest == null) {
                warn("Select a guest in the table first.");
                return;
            }
            Guest guest = selectedGuest;
            if (!confirm("Delete " + guest.getFullName() + " permanently?", "Delete guest")) {
                return;
            }
            runAsync(() -> guestDAO.delete(guest.getId()), ok -> {
                toast(guest.getFullName() + " deleted", Toast.Type.INFO);
                clearForm();
                refresh();
            });
        });

        clear.addActionListener(e -> clearForm());

        // KeyListener: live search while typing (short delay so we don't query on every key)
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                searchDelay.restart();
            }
        });
        searchDelay.setRepeats(false);

        // ListSelectionListener: clicking a row loads it into the form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    fillForm(guests.get(table.convertRowIndexToModel(row)));
                }
            }
        });

        // MouseListener: double-click a row to see the guest profile
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && selectedGuest != null) {
                    showProfile(selectedGuest);
                }
            }
        });

        // ===================== LAYOUT =====================
        table.getColumnModel().getColumn(0).setCellRenderer(new AvatarNameRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        A11y.describe(table, "Guests table", "List of guests. Use arrow keys to select, double-click for the profile.");

        JPanel formBody = new JPanel(new BorderLayout(0, 18));
        formBody.setOpaque(false);
        formBody.add(panel, BorderLayout.NORTH);
        formBody.add(buttons, BorderLayout.CENTER);

        RoundedPanel formCard = new RoundedPanel(new BorderLayout(0, 18));
        JPanel formHead = new JPanel(new GridLayout(2, 1));
        formHead.setOpaque(false);
        formHead.add(formTitle);
        formHead.add(new StyledLabel("Fields with a red outline need fixing", StyledLabel.Style.SMALL));
        formCard.add(formHead, BorderLayout.NORTH);
        formCard.add(formBody, BorderLayout.CENTER);
        JPanel formHolder = new JPanel(new BorderLayout());
        formHolder.setOpaque(false);
        formHolder.add(formCard, BorderLayout.NORTH);
        formHolder.setPreferredSize(new Dimension(450, 0));

        JPanel tableHead = new JPanel(new BorderLayout(12, 0));
        tableHead.setOpaque(false);
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        titles.add(new StyledLabel("All guests", StyledLabel.Style.HEADING));
        titles.add(countLabel);
        tableHead.add(titles, BorderLayout.WEST);
        tableHead.add(searchField, BorderLayout.EAST);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 14));
        tableCard.add(tableHead, BorderLayout.NORTH);
        tableCard.add(Tables.scroll(table), BorderLayout.CENTER);

        add(formHolder, BorderLayout.WEST);
        add(tableCard, BorderLayout.CENTER);
        clearForm();
    }

    @Override
    public String getTitle() {
        return "Guests";
    }

    @Override
    public String getSubtitle() {
        return "Register guests and keep their details up to date";
    }

    @Override
    public String getIconName() {
        return "users";
    }

    @Override
    public void refresh() {
        String keyword = searchField.getText().trim();
        runAsync(() -> keyword.isEmpty() ? guestDAO.findAll() : guestDAO.search(keyword), list -> {
            guests.clear();
            guests.addAll(list);
            model.setRowCount(0);
            for (Guest g : list) {
                model.addRow(new Object[]{g.getFullName(), g.getGender(), g.getPhone(), g.getNationality()});
            }
            Tables.revealRows(table);
            if (highlightName != null) {
                Tables.highlight(table, 0, highlightName);
                highlightName = null;
            }
            countLabel.setText(list.size() + (list.size() == 1 ? " guest" : " guests")
                    + (keyword.isEmpty() ? "" : " matching \"" + keyword + "\""));
        });
    }

    /** Validates the form; returns a Guest, or null (after showing what is wrong). */
    private Guest readForm() {
        if (!nameField.check() || !phoneField.check() || !emailField.check() || !idField.check()) {
            return null;
        }
        if (genderGroup.getSelection() == null) {
            warn("Please select a gender.");
            return null;
        }
        Object nationality = nationalityBox.getEditor().getItem();
        return new Guest(0, nameField.getText().trim(), phoneField.getText().trim(), emailField.getText().trim(),
                idField.getText().trim(), nationality == null ? "" : nationality.toString().trim(),
                male.isSelected() ? "Male" : "Female");
    }

    private void fillForm(Guest g) {
        selectedGuest = g;
        nameField.setText(g.getFullName());
        phoneField.setText(g.getPhone());
        emailField.setText(g.getEmail() == null ? "" : g.getEmail());
        idField.setText(g.getIdNumber());
        if ("Male".equals(g.getGender())) {
            male.setSelected(true);
        } else if ("Female".equals(g.getGender())) {
            female.setSelected(true);
        } else {
            genderGroup.clearSelection();
        }
        nationalityBox.setSelectedItem(g.getNationality());
        formTitle.setText("Edit guest #" + g.getId());
        update.setEnabled(true);
        delete.setEnabled(true);
    }

    private void clearForm() {
        selectedGuest = null;
        table.clearSelection();
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        idField.setText("");
        genderGroup.clearSelection();
        nationalityBox.setSelectedIndex(0);
        formTitle.setText("Register guest");
        update.setEnabled(false);
        delete.setEnabled(false);
    }

    /** Uses the Person type: Guest's own getDisplayName() / getRole() run (POLYMORPHISM). */
    private void showProfile(Guest guest) {
        Person person = guest;
        JOptionPane.showMessageDialog(frame(),
                person.getDisplayName()
                        + "\n\nRole: " + person.getRole()
                        + "\nGender: " + guest.getGender()
                        + "\nPhone: " + guest.getPhone()
                        + "\nEmail: " + (guest.getEmail() == null || guest.getEmail().isEmpty() ? "-" : guest.getEmail())
                        + "\nID / Passport: " + guest.getIdNumber(),
                "Guest profile", JOptionPane.INFORMATION_MESSAGE);
    }
}
