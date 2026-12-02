package ui;

import java.awt.BorderLayout;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import abstract_classes.Collaborator;
import service.UserService;

public class ArchivedCollaboratorsFrame extends JDialog {

    public ArchivedCollaboratorsFrame(JFrame owner, Collaborator loggedUser) {
        super(owner, "StoreCore - Colaboradores arquivados", true);

        List<Collaborator> collaborators =
            new UserService().listArchivedCollaborators(loggedUser);

        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Nome", "CPF", "E-mail", "Telefone",
                         "Cargo", "Hierarquia", "Salário"}, 0
        );

        for (Collaborator c : collaborators) {
            model.addRow(new Object[]{
                c.getName(), c.getCpf(), c.getEmail(), c.getPhoneNumber(),
                c.getPosition(), c.getHierarchy(), c.getWage()
            });
        }

        JTable table = new JTable(model);
        table.setDefaultEditor(Object.class, null);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (collaborators.isEmpty()) {
            add(new JLabel("Não há colaboradores arquivados.", SwingConstants.CENTER),
                BorderLayout.NORTH);
        }

        JButton back = new JButton("Voltar");
        back.addActionListener(e -> dispose());
        JPanel footer = new JPanel();
        footer.add(back);
        add(footer, BorderLayout.SOUTH);

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(850, 380);
        setLocationRelativeTo(owner);
    }
}