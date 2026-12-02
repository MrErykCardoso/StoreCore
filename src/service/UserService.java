package service;

import java.util.List;

import abstract_classes.Collaborator;
import database.CollaboratorDAO;
import database.CustomerDAO;
import models.person_models.CEO;
import models.person_models.Customer;
import models.person_models.Manager;
import models.person_models.Worker;

public class UserService {

    private final CollaboratorDAO collaboratorDAO = new CollaboratorDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    // 1. Login e permissões

    public Collaborator login(String cpf, String auth) {
        if (blank(cpf) || blank(auth)) {
            return null;
        }

        Collaborator user = collaboratorDAO.findActiveByCpf(cpf.trim());

        if (user == null || !auth.equals(user.getAuth())) {
            return null;
        }

        return user;
    }

    private Collaborator requireActiveUser(Collaborator loggedUser) {
        if (loggedUser == null || blank(loggedUser.getId())) {
            throw new SecurityException("É necessário iniciar uma sessão.");
        }

        // Reconsulta o cadastro para considerar arquivamento ou mudança
        // de perfil ocorridos depois do login.
        Collaborator current = collaboratorDAO.findById(loggedUser.getId());

        if (current == null) {
            throw new SecurityException("O colaborador não está mais ativo.");
        }

        return current;
    }

    private void requireManagerOrCEO(Collaborator loggedUser) {
        Collaborator current = requireActiveUser(loggedUser);

        if (!(current instanceof Manager) && !(current instanceof CEO)) {
            throw new SecurityException("Acesso permitido apenas a gerente ou CEO.");
        }
    }

    private void requireCEO(Collaborator loggedUser) {
        if (!(requireActiveUser(loggedUser) instanceof CEO)) {
            throw new SecurityException("Acesso permitido apenas ao CEO.");
        }
    }

    // 2. Clientes

    public List<Customer> listCustomers(Collaborator loggedUser) {
        requireActiveUser(loggedUser);
        return customerDAO.findAll();
    }

    public List<Customer> listArchivedCustomers(Collaborator loggedUser) {
        requireActiveUser(loggedUser);
        return customerDAO.findArchived();
    }

    public String addCustomer(Collaborator loggedUser, Customer customer) {
        requireManagerOrCEO(loggedUser);

        Customer validated = new Customer(
            required(customer.getName(), "Nome"),
            optional(customer.getCpf()),
            optional(customer.getEmail()),
            required(customer.getPhoneNumber(), "Telefone")
        );

        return customerDAO.save(validated);
    }

    public void editCustomer(Collaborator loggedUser, Customer changes) {
        requireManagerOrCEO(loggedUser);

        String id = required(changes.getId(), "ID do cliente");
        Customer current = customerDAO.findById(id);

        if (current == null) {
            throw new IllegalArgumentException("Cliente ativo não encontrado.");
        }

        current.setName(required(
            keepIfBlank(changes.getName(), current.getName()), "Nome"
        ));
        current.setPhoneNumber(required(
            keepIfBlank(changes.getPhoneNumber(), current.getPhoneNumber()),
            "Telefone"
        ));
        current.setCpf(keepIfBlank(changes.getCpf(), current.getCpf()));
        current.setEmail(keepIfBlank(changes.getEmail(), current.getEmail()));

        customerDAO.update(current);
    }

    public CustomerDAO.RemovalResult removeCustomer(
            Collaborator loggedUser, String customerId) {
        requireManagerOrCEO(loggedUser);
        return customerDAO.deleteById(required(customerId, "ID do cliente"));
    }

    // 3. Colaboradores

    public List<Collaborator> listCollaborators(Collaborator loggedUser) {
        requireManagerOrCEO(loggedUser);
        return collaboratorDAO.findAll();
    }

    public List<Collaborator> listArchivedCollaborators(Collaborator loggedUser) {
        requireManagerOrCEO(loggedUser);
        return collaboratorDAO.findArchived();
    }

    public String addCollaborator(Collaborator loggedUser, Collaborator candidate) {
        requireCEO(loggedUser);

        Collaborator validated = buildCollaborator(
            null, candidate.getName(), candidate.getCpf(), candidate.getEmail(),
            candidate.getPhoneNumber(), candidate.getAuth(), candidate.getPosition(),
            candidate.getHierarchy(), candidate.getWage()
        );

        return collaboratorDAO.save(validated);
    }

    // Mantém a chamada já usada pela tela atual, que envia um objeto completo.
    public void editCollaborator(Collaborator loggedUser, Collaborator changes) {
        editCollaborator(
            loggedUser, changes.getId(), changes.getName(), changes.getCpf(),
            changes.getEmail(), changes.getPhoneNumber(), changes.getAuth(),
            changes.getPosition(), changes.getHierarchy(), changes.getWage()
        );
    }

    // A tela da etapa 4 usará esta versão para edição parcial.
    // Hierarquia e remuneração em branco chegam como null.
    public void editCollaborator(
            Collaborator loggedUser, String id, String name, String cpf,
            String email, String phone, String auth, String position,
            Integer hierarchy, Double wage) {

        requireCEO(loggedUser);
        Collaborator current = collaboratorDAO.findById(
            required(id, "ID do colaborador")
        );

        if (current == null) {
            throw new IllegalArgumentException("Colaborador ativo não encontrado.");
        }

        Collaborator updated = buildCollaborator(
            current.getId(),
            keepIfBlank(name, current.getName()),
            keepIfBlank(cpf, current.getCpf()),
            keepIfBlank(email, current.getEmail()),
            keepIfBlank(phone, current.getPhoneNumber()),
            blank(auth) ? current.getAuth() : auth,
            keepIfBlank(position, current.getPosition()),
            hierarchy == null ? current.getHierarchy() : hierarchy,
            wage == null ? current.getWage() : wage
        );

        collaboratorDAO.update(updated);
    }

    public void removeCollaborator(Collaborator loggedUser, String collaboratorId) {
        requireCEO(loggedUser);
        collaboratorDAO.deleteById(required(collaboratorId, "ID do colaborador"));
    }

    // 4. Validação e construção dos modelos

    private Collaborator buildCollaborator(
            String id, String name, String cpf, String email, String phone,
            String auth, String position, int hierarchy, double wage) {

        name = required(name, "Nome");
        cpf = required(cpf, "CPF");
        email = required(email, "E-mail");
        phone = required(phone, "Telefone");
        position = required(position, "Cargo");

        if (blank(auth)) {
            throw new IllegalArgumentException("Senha é obrigatória.");
        }

        if (!Double.isFinite(wage) || wage < 0) {
            throw new IllegalArgumentException(
                "A remuneração deve ser um número maior ou igual a zero."
            );
        }

        switch (hierarchy) {
            case 1:
                return new Worker(id, name, cpf, email, phone, auth,
                                  position, hierarchy, wage);
            case 2:
                return new Manager(id, name, cpf, email, phone, auth,
                                   position, hierarchy, wage);
            case 3:
                return new CEO(id, name, cpf, email, phone, auth,
                               position, hierarchy, wage);
            default:
                throw new IllegalArgumentException("A hierarquia deve ser 1, 2 ou 3.");
        }
    }

    private static boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String required(String value, String field) {
        if (blank(value)) {
            throw new IllegalArgumentException(field + " é obrigatório.");
        }
        return value.trim();
    }

    private static String optional(String value) {
        return blank(value) ? null : value.trim();
    }

    private static String keepIfBlank(String entered, String current) {
        return blank(entered) ? current : entered.trim();
    }
}