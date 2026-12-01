package com.hotel.view;

import com.hotel.dao.GuestDAO;
import com.hotel.model.Guest;
import com.hotel.model.Person;
import com.hotel.view.components.ValidatedTextField;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;

/** Register and manage guests. */
public class GuestPanel extends BasePanel<Guest> {

    private static final String[] NATIONALITIES = {
            "Sierra Leonean", "Guinean", "Liberian", "Nigerian", "Ghanaian", "Gambian",
            "British", "American", "Chinese", "Lebanese", "Other"};
    private static final String EMAIL = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";

    private ValidatedTextField txtName;
    private ValidatedTextField txtPhone;
    private ValidatedTextField txtEmail;
    private ValidatedTextField txtIdNumber;
    private JComboBox<String> cmbNationality;

    public GuestPanel() {
        super(new GuestDAO());
        initUI();
    }

    @Override
    protected String getTitle() {
        return "Guests";
    }

    @Override
    protected String[] getColumns() {
        return new String[]{"ID", "Full name", "Phone", "Email", "ID / Passport", "Nationality"};
    }

    @Override
    protected Object[] toRow(Guest g) {
        return new Object[]{g.getId(), g.getFullName(), g.getPhone(), g.getEmail(), g.getIdNumber(), g.getNationality()};
    }

    @Override
    protected void buildForm() {
        txtName = new ValidatedTextField(16, "e.g. Aminata Kamara", s -> s.length() >= 3,
                "Full name, at least 3 characters");
        txtPhone = new ValidatedTextField(16, "e.g. +232 76 123456", s -> s.matches("\\+?[0-9 ]{7,16}"),
                "Phone number: digits and spaces, optional leading +");
        txtEmail = new ValidatedTextField(16, "optional", s -> s.isEmpty() || s.matches(EMAIL),
                "Email address (optional)");
        txtIdNumber = new ValidatedTextField(16, "National ID or passport", s -> s.length() >= 4,
                "National ID or passport number");
        cmbNationality = new JComboBox<>(NATIONALITIES);
        cmbNationality.setEditable(true); // users can type a nationality not in the list (inclusivity)

        addField("Full name:", 'F', txtName, "Guest's full name");
        addField("Phone:", 'H', txtPhone, "Guest's phone number");
        addField("Email:", 'E', txtEmail, "Guest's email address");
        addField("ID / Passport:", 'I', txtIdNumber, "Identity document number");
        addField("Nationality:", 'N', cmbNationality, "Choose or type a nationality");
    }

    @Override
    protected Guest readForm() {
        if (!require(txtName.isValidInput(), "Enter the guest's full name.", txtName)
                || !require(txtPhone.isValidInput(), "Enter a valid phone number.", txtPhone)
                || !require(txtEmail.isValidInput(), "Enter a valid email address or leave it empty.", txtEmail)
                || !require(txtIdNumber.isValidInput(), "Enter an ID or passport number.", txtIdNumber)) {
            return null;
        }
        Object nationality = cmbNationality.getEditor().getItem();
        return new Guest(0, txtName.getText().trim(), txtPhone.getText().trim(), txtEmail.getText().trim(),
                txtIdNumber.getText().trim(), nationality == null ? "" : nationality.toString().trim());
    }

    @Override
    protected void fillForm(Guest g) {
        txtName.setText(g.getFullName());
        txtPhone.setText(g.getPhone());
        txtEmail.setText(g.getEmail() == null ? "" : g.getEmail());
        txtIdNumber.setText(g.getIdNumber());
        cmbNationality.setSelectedItem(g.getNationality());
    }

    @Override
    protected void clearForm() {
        txtName.setText("");
        txtPhone.setText("");
        txtEmail.setText("");
        txtIdNumber.setText("");
        cmbNationality.setSelectedIndex(0);
        txtName.requestFocusInWindow();
    }

    /** Overrides the default details dialog; uses Person's polymorphic getDisplayName(). */
    @Override
    protected void showDetails(Guest g) {
        Person p = g; // treated as a Person - the Guest version of getDisplayName() runs
        JOptionPane.showMessageDialog(this,
                p.getDisplayName() + "\n\nRole: " + p.getRole() + "\nPhone: " + g.getPhone()
                        + "\nEmail: " + g.getEmail() + "\nID: " + g.getIdNumber(),
                "Guest profile", JOptionPane.INFORMATION_MESSAGE);
    }
}
