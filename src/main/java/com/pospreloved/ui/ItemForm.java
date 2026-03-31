package com.pospreloved.ui;

import com.pospreloved.entity.Category;
import com.pospreloved.entity.Condition;
import com.pospreloved.entity.Item;
import com.pospreloved.entity.ItemStatus;
import com.pospreloved.entity.Size;
import com.pospreloved.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

@Component
public class ItemForm extends JFrame {

    private final ItemService itemService;

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtId;
    private JTextField txtName;
    private JComboBox<Category> cbCategory;
    private JComboBox<Size> cbSize;
    private JComboBox<Condition> cbCondition;
    private JTextField txtPrice;
    private JLabel lblStatus;

    @Autowired
    public ItemForm(ItemService itemService) {
        super("Item Preloved");
        this.itemService = itemService;
        initUI();
        loadData();
    }

    private void initUI() {
        setSize(900, 520);
        setLayout(new BorderLayout(10, 10));

        // Table
        model = new DefaultTableModel(new Object[]{"ID", "Nama", "Kategori", "Ukuran", "Kondisi", "Harga", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> onTableSelect());
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Form panel
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Form Item"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtId = new JTextField(); txtId.setEditable(false);
        txtName = new JTextField();
        cbCategory = new JComboBox<>(Category.values());
        cbSize = new JComboBox<>(Size.values());
        cbCondition = new JComboBox<>(Condition.values());
        txtPrice = new JTextField();
        lblStatus = new JLabel("-");

        int y = 0;
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("ID"), gbc);
        gbc.gridx=1; gbc.gridy=y++; form.add(txtId, gbc);
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Nama"), gbc);
        gbc.gridx=1; gbc.gridy=y++; form.add(txtName, gbc);
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Kategori"), gbc);
        gbc.gridx=1; gbc.gridy=y++; form.add(cbCategory, gbc);
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Ukuran"), gbc);
        gbc.gridx=1; gbc.gridy=y++; form.add(cbSize, gbc);
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Kondisi"), gbc);
        gbc.gridx=1; gbc.gridy=y++; form.add(cbCondition, gbc);
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Harga"), gbc);
        gbc.gridx=1; gbc.gridy=y++; form.add(txtPrice, gbc);
        gbc.gridx=0; gbc.gridy=y; form.add(new JLabel("Status"), gbc);
        gbc.gridx=1; gbc.gridy=y++; form.add(lblStatus, gbc);

        JPanel right = new JPanel(new BorderLayout());
        right.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnNew = new JButton("Baru");
        JButton btnSave = new JButton("Simpan");
        JButton btnDelete = new JButton("Hapus");
        JButton btnRefresh = new JButton("Refresh");
        actions.add(btnNew);
        actions.add(btnSave);
        actions.add(btnDelete);
        actions.add(btnRefresh);
        right.add(actions, BorderLayout.SOUTH);

        add(right, BorderLayout.EAST);

        btnNew.addActionListener(e -> clearForm());
        btnSave.addActionListener(e -> saveItem());
        btnDelete.addActionListener(e -> deleteItem());
        btnRefresh.addActionListener(e -> loadData());
    }

    private void loadData() {
        model.setRowCount(0);
        List<Item> items = itemService.findAll();
        for (Item i : items) {
            model.addRow(new Object[]{ i.getId(), i.getName(), i.getCategory(), i.getSize(), i.getCondition(), i.getPrice(), i.getStatus() });
        }
        clearForm();
    }

    private void onTableSelect() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtId.setText(String.valueOf(model.getValueAt(row, 0)));
        txtName.setText(String.valueOf(model.getValueAt(row, 1)));
        cbCategory.setSelectedItem(Category.valueOf(String.valueOf(model.getValueAt(row, 2))));
        cbSize.setSelectedItem(Size.valueOf(String.valueOf(model.getValueAt(row, 3))));
        cbCondition.setSelectedItem(Condition.valueOf(String.valueOf(model.getValueAt(row, 4))));
        txtPrice.setText(String.valueOf(model.getValueAt(row, 5)));
        lblStatus.setText(String.valueOf(model.getValueAt(row, 6)));
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        cbCategory.setSelectedIndex(0);
        cbSize.setSelectedIndex(0);
        cbCondition.setSelectedIndex(0);
        txtPrice.setText("");
        lblStatus.setText("-");
        table.clearSelection();
    }

    private void saveItem() {
        try {
            String name = txtName.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama wajib diisi", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            BigDecimal price = new BigDecimal(txtPrice.getText().trim());
            Item item = new Item();
            if (!txtId.getText().isEmpty()) {
                item.setId(Long.parseLong(txtId.getText()));
                // keep status when editing existing
                itemService.findById(item.getId()).ifPresent(existing -> item.setStatus(existing.getStatus()));
            } else {
                item.setStatus(ItemStatus.AVAILABLE);
            }
            item.setName(name);
            item.setCategory((Category) cbCategory.getSelectedItem());
            item.setSize((Size) cbSize.getSelectedItem());
            item.setCondition((Condition) cbCondition.getSelectedItem());
            item.setPrice(price);
            itemService.save(item);
            loadData();
            JOptionPane.showMessageDialog(this, "Disimpan", "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteItem() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris terlebih dahulu", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Long id = Long.parseLong(String.valueOf(model.getValueAt(row, 0)));
        int ok = JOptionPane.showConfirmDialog(this, "Hapus item ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try {
                itemService.deleteById(id);
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
