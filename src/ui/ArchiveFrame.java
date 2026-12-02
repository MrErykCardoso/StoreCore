package ui;

import java.awt.GridLayout;
import javax.swing.*;

import abstract_classes.Collaborator;
import models.person_models.CEO;
import models.person_models.Manager;

public class ArchiveFrame extends JFrame {

    public ArchiveFrame(Collaborator loggedUser) {
        super("StoreCore - Arquivos");

        JButton customers = new JButton("Clientes arquivados");
        JButton collaborators = new JButton("Colaboradores arquivados");
        JButton back = new JButton("Voltar");

        collaborators.setEnabled(
            loggedUser instanceof Manager || loggedUser instanceof CEO
        );

        customers.addActionListener(e -> {
            try {
                new ArchivedCustomersFrame(this, loggedUser).setVisible(true);
            } catch (RuntimeException ex) {
                showError(ex);
            }
        });

        collaborators.addActionListener(e -> {
            try {
                new ArchivedCollaboratorsFrame(this, loggedUser).setVisible(true);
            } catch (RuntimeException ex) {
                showError(ex);
            }
        });

        back.addActionListener(e -> {
            new MenuFrame(loggedUser).setVisible(true);
            dispose();
        });

        JPanel panel = new JPanel(new GridLayout(3, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        panel.add(customers);
        panel.add(collaborators);
        panel.add(back);

        setContentPane(panel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(360, 200);
        setLocationRelativeTo(null);
    }

    private void showError(RuntimeException ex) {
        JOptionPane.showMessageDialog(
            this, ex.getMessage(), "Erro ao abrir arquivo", JOptionPane.ERROR_MESSAGE
        );
    }
}