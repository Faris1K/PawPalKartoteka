package pawpal;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;

public class PawPalForm {
    private JPanel mainPanel;
    private JTextField nameField;
    private JTextField ageField;
    private JTextField breedField;
    private JComboBox<String> statusCombo;
    private JComboBox<String> sizeCombo;
    private JTable dogTable;
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton adoptButton;
    private JButton exportButton;

    private DogManager manager;
    private String selectedDogId = null; //pamti id psa kad kliknem red u tabeli

    public PawPalForm() {
        ensureComponentsInitialized();
        manager = new DogManager();

        statusCombo.addItem("U skloništu"); //puni padajucu listu s opcijom "u sklonistu"
        statusCombo.addItem("Udomljen");
        statusCombo.addItem("Na liječenju");

        sizeCombo.addItem("Mali");
        sizeCombo.addItem("Srednji");
        sizeCombo.addItem("Veliki");

        loadDataIntoTable(); //ucita iz baze cim se otvori forma

        dogTable.addMouseListener(new MouseAdapter() { //klikom na red podaci se prebace u polja i sacuva se id
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = dogTable.getSelectedRow();
                if (selectedRow != -1) {
                    selectedDogId = dogTable.getValueAt(selectedRow, 0).toString();
                    nameField.setText(dogTable.getValueAt(selectedRow, 1).toString());
                    ageField.setText(dogTable.getValueAt(selectedRow, 2).toString());
                    breedField.setText(dogTable.getValueAt(selectedRow, 3).toString());
                    statusCombo.setSelectedItem(dogTable.getValueAt(selectedRow, 4).toString());
                    sizeCombo.setSelectedItem(dogTable.getValueAt(selectedRow, 5).toString());
                }
            }
        });

        addButton.addActionListener(e -> { //provjeri unos te napravi psa, upisi u bazu i osvjezi tabelu
            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();
            String breed = breedField.getText().trim();
            String status = (String) statusCombo.getSelectedItem();
            String size = (String) sizeCombo.getSelectedItem();

            if (name.isEmpty() || ageText.isEmpty() || breed.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Sva polja moraju biti popunjena.");
                return;
            }

            try {
                int age = Integer.parseInt(ageText);
                if (age < 0) {
                    JOptionPane.showMessageDialog(null, "Dob mora biti pozitivan broj.");
                    return;
                }

                Dog dog = new Dog(name, age, breed, status, size);
                manager.addDog(dog);

                loadDataIntoTable();
                clearFields();
                JOptionPane.showMessageDialog(null, "Pas je upisan u kartoteku.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Dob mora biti cijeli broj.");
            }
        });

        updateButton.addActionListener(e -> { //azurira izmjenjena polja u zapisu pomocu zapamcenog id-a
            if (selectedDogId == null) {
                JOptionPane.showMessageDialog(null, "Prvo odaberite psa iz tablice.");
                return;
            }

            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();
            String breed = breedField.getText().trim();
            String status = (String) statusCombo.getSelectedItem();
            String size = (String) sizeCombo.getSelectedItem();

            if (name.isEmpty() || ageText.isEmpty() || breed.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Sva polja moraju biti popunjena.");
                return;
            }

            try {
                int age = Integer.parseInt(ageText);
                if (age < 0) {
                    JOptionPane.showMessageDialog(null, "Dob mora biti pozitivan broj.");
                    return;
                }

                manager.updateDog(selectedDogId, name, age, breed, status, size);

                loadDataIntoTable();
                clearFields();
                JOptionPane.showMessageDialog(null, "Karton psa je ažuriran.");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Dob mora biti cijeli broj.");
            }
        });

        deleteButton.addActionListener(e -> { //brise odabrani zapis iz baze nakon potvrde
            int selectedRow = dogTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(null, "Prvo odaberite karton u tablici za brisanje.");
                return;
            }

            String idToDelete = dogTable.getValueAt(selectedRow, 0).toString();

            int potvrda = JOptionPane.showConfirmDialog(
                    null,
                    "Jeste li sigurni da želite izbrisati ovaj karton?",
                    "Potvrda brisanja",
                    JOptionPane.YES_NO_OPTION
            );

            if (potvrda == JOptionPane.YES_OPTION) {
                manager.deleteDog(idToDelete);
                loadDataIntoTable();
                clearFields();
                JOptionPane.showMessageDialog(null, "Karton je izbrisan.");
            }
        });

        adoptButton.addActionListener(e -> { // trazi potvrdu pa mijenja status u udomljen (ne brise se pas iz baze)
            int selectedRow = dogTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(null, "Prvo odaberite psa iz tablice za udomljavanje.");
                return;
            }

            String idToAdopt = dogTable.getValueAt(selectedRow, 0).toString();
            String dogName = dogTable.getValueAt(selectedRow, 1).toString();

            int potvrda = JOptionPane.showConfirmDialog(
                    null,
                    "Potvrđujete li udomljenje za psa: " + dogName + "?",
                    "Potvrda udomljenja",
                    JOptionPane.YES_NO_OPTION
            );

            if (potvrda == JOptionPane.YES_OPTION) {
                manager.adoptDog(idToAdopt);
                loadDataIntoTable();
                clearFields();
                JOptionPane.showMessageDialog(null, "Status psa je promijenjen u 'Udomljen'");
            }
        });

        exportButton.addActionListener(e -> { //izvuce podatke i snimi u tekst fajl
            try {
                String fileName = "pawpal_izvjestaj.txt";
                manager.exportReport(fileName);
                JOptionPane.showMessageDialog(null, "Izvještaj je uspješno spremljen u: " + fileName);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Greška pri exportu izvještaja: " + ex.getMessage());
            }
        });
    }

    private void ensureComponentsInitialized() { //rezerva u slucaju da komponente nisu napravljene
        if (mainPanel != null && nameField != null && ageField != null && breedField != null
                && statusCombo != null && sizeCombo != null && dogTable != null
                && addButton != null && updateButton != null && deleteButton != null
                && adoptButton != null && exportButton != null) {
            return;
        }

        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        nameField = new JTextField(15);
        ageField = new JTextField(15);
        breedField = new JTextField(15);
        statusCombo = new JComboBox<>();
        sizeCombo = new JComboBox<>();

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 8, 8));
        formPanel.add(new JLabel("Ime psa:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Dob:"));
        formPanel.add(ageField);
        formPanel.add(new JLabel("Pasmina:"));
        formPanel.add(breedField);
        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusCombo);
        formPanel.add(new JLabel("Veličina:"));
        formPanel.add(sizeCombo);

        addButton = new JButton("Upiši psa");
        updateButton = new JButton("Ažuriraj");
        deleteButton = new JButton("Briši");
        adoptButton = new JButton("Udomi psa");
        exportButton = new JButton("Export");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(adoptButton);
        buttonPanel.add(exportButton);

        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        dogTable = new JTable();
        JScrollPane tableScrollPane = new JScrollPane(dogTable);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);
    }

    private void loadDataIntoTable() { //uzima liste iz baze i pravi redove u tabeli
        ArrayList<Dog> list = manager.getAllDogs();

        DefaultTableModel model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Ime");
        model.addColumn("Dob");
        model.addColumn("Pasmina");
        model.addColumn("Status");
        model.addColumn("Veličina");

        for (Dog d : list) {
            model.addRow(new Object[]{
                    d.getId(),
                    d.getName(),
                    d.getAge(),
                    d.getBreed(),
                    d.getStatus(),
                    d.getSize()
            });
        }

        dogTable.setModel(model);
    }

    private void clearFields() { //reset polja
        selectedDogId = null;
        nameField.setText("");
        ageField.setText("");
        breedField.setText("");
        statusCombo.setSelectedIndex(0);
        sizeCombo.setSelectedIndex(0);
        dogTable.clearSelection();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}