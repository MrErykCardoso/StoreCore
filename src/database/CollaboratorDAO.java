package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import abstract_classes.Collaborator;
import models.person_models.CEO;
import models.person_models.Manager;
import models.person_models.Worker;

/**Classe de DAO com funções de manipualção de dados no bando de dados via SQL. @author @MrErykCardoso.*/
public class CollaboratorDAO {
    // Sparação de responsabilidades;
    // Garante persistência no banco de dados;

    public String save(Collaborator c) {
        String sql =
            "INSERT INTO collaborator (name, cpf, email, phone_number, auth, position, hierarchy, wage, role) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";

        //Cria uma conexão com o banco usando a classe factory e prepara uma declaração que substitue os valores inseridos na criação do contructor dentro da query SQL.
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getName());
            ps.setString(2, c.getCpf());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPhoneNumber());
            ps.setString(5, c.getAuth());
            ps.setString(6, c.getPosition());
            ps.setInt(7, c.getHierarchy());
            ps.setDouble(8, c.getWage());
            ps.setString(9, roleOf(c));
            
            //Depois da query preparada ela é executada e retorna o id criado pelo postgres.
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getString("id");
            }

        //Lança erros relacionados a execução.
        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar collaborator.", e);
        }
    }

    //Futuramente fazer update para dar update em dados específicos (dessa forma só posso atualizar todos os dados de uma vez);
    public void update(Collaborator c) {
        String sql =
            "UPDATE collaborator SET name=?, cpf=?, email=?, phone_number=?, auth=?, position=?, hierarchy=?, wage=?, role=? " +
            "WHERE id=?::uuid";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, c.getName());
            ps.setString(2, c.getCpf());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPhoneNumber());
            ps.setString(5, c.getAuth());
            ps.setString(6, c.getPosition());
            ps.setInt(7, c.getHierarchy());
            ps.setDouble(8, c.getWage());
            ps.setString(9, roleOf(c));
            ps.setString(10, c.getId());

            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar collaborator.", e);
        }
    }

    public void deleteById(String id) {
    String sql =
        "WITH removed AS (" +
        "    DELETE FROM collaborator WHERE id = ?::uuid " +
        "    RETURNING id, name, cpf, email, phone_number, " +
        "              position, hierarchy, wage, role" +
        ") " +
        "INSERT INTO archived_collaborator " +
        "    (id, name, cpf, email, phone_number, position, hierarchy, wage, role) " +
        "SELECT id, name, cpf, email, phone_number, position, hierarchy, wage, role " +
        "FROM removed";

    try (Connection conn = ConnectionFactory.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, id);

        if (ps.executeUpdate() == 0) {
            throw new IllegalArgumentException("Colaborador ativo não encontrado.");
        }
    } catch (java.sql.SQLException e) {
        throw new RuntimeException("Erro ao arquivar colaborador.", e);
    }
}

    public Collaborator findById(String id) {
        String sql =
            "SELECT id, name, cpf, email, phone_number, auth, position, hierarchy, wage, role " +
            "FROM collaborator WHERE id = ?::uuid";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar collaborator por id.", e);
        }
    }  

    public List<Collaborator> findArchived() {
        String sql =
            "SELECT id, name, cpf, email, phone_number, NULL AS auth, " +
            "       position, hierarchy, wage, role " +
            "FROM archived_collaborator ORDER BY hierarchy DESC, name, id";

            List<Collaborator> collaborators = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Collaborator collaborator = map(rs);
                collaborator.deactivate();
                collaborators.add(collaborator);
            }

            return collaborators;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar colaboradores arquivados.", e);
        }
    }

    public Collaborator findActiveByCpf(String cpf) {
        String sql =
            "SELECT id, name, cpf, email, phone_number, auth, " +
            "       position, hierarchy, wage, role " +
            "FROM collaborator WHERE cpf = ?";

        try (Connection conn = ConnectionFactory.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cpf.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar colaborador ativo por CPF.", e);
        }
    }

    public List<Collaborator> findAll() {
        String sql =
            "SELECT id, name, cpf, email, phone_number, auth, position, hierarchy, wage, role " +
            "FROM collaborator ORDER BY hierarchy DESC, name";

        List<Collaborator> list = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(map(rs));
            return list;

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar collaborators.", e);
        }
    }

    // ----------------- helpers -----------------

    private Collaborator map(ResultSet rs) throws Exception {
        String id = rs.getString("id");
        String name = rs.getString("name");
        String cpf = rs.getString("cpf");
        String email = rs.getString("email");
        String phone = rs.getString("phone_number");
        String auth = rs.getString("auth");
        String position = rs.getString("position");
        int hierarchy = rs.getInt("hierarchy");
        double wage = rs.getDouble("wage");
        String role = rs.getString("role");

        if ("CEO".equals(role)) {
            return new CEO(id, name, cpf, email, phone, auth, position, hierarchy, wage);
        }
        if ("MANAGER".equals(role)) {
            return new Manager(id, name, cpf, email, phone, auth, position, hierarchy, wage);
        }
        return new Worker(id, name, cpf, email, phone, auth, position, hierarchy, wage);
    }

    private String roleOf(Collaborator c) {
        if (c instanceof CEO) return "CEO";
        if (c instanceof Manager) return "MANAGER";
        return "WORKER";
    }
}
