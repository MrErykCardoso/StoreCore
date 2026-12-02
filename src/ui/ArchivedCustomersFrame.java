package ui;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import abstract_classes.Collaborator;
import models.person_models.Customer;
import service.UserService;

public class ArchivedCustomersFrame extends JDialog {

    public ArchivedCustomersFrame(JFrame owner, Collaborator loggedUser) {
        super(owner, "StoreCore - Clientes arquivados", true);

        List<Customer> customers =
            new UserService().listArchivedCustomers(loggedUser);

        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Nome", "CPF", "E-mail", "Telefone", "Compras/serviços"}, 0
        );

        for (Customer c : customers) {
            model.addRow(new Object[]{
                c.getName(), c.getCpf(), c.getEmail(),
                c.getPhoneNumber(), c.getPurchaseCount()
            });
        }

        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (customers.isEmpty()) {
            add(new JLabel("Não há clientes arquivados.", SwingConstants.CENTER),
                BorderLayout.NORTH);
        }

        JButton back = new JButton("Voltar");
        back.addActionListener(e -> dispose());
        JPanel footer = new JPanel();
        footer.add(back);
        add(footer, BorderLayout.SOUTH);

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(720, 380);
        setLocationRelativeTo(owner);
    }
}