package database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import models.person_models.Customer;

/**Classe de DAO com funções de manipualção de dados no bando de dados via SQL. @author @MrErykCardoso*/

public class CustomerDAO {

    public String save(Customer customer) {
        String sql = "INSERT INTO customer (name, cpf, email, phone_number, purchase_count) VALUES (?, NULLIF(btrim(?), ''), ?, ?, ?) RETURNING id";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customer.getName());
            ps.setString(2, customer.getCpf());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhoneNumber());
            ps.setInt(5, customer.getPurchaseCount());

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getString("id");
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao salvar customer.", e);
        }
    }

    public void update(Customer customer) {
        String sql = "UPDATE customer SET name = ?, cpf = NULLIF(btrim(?), ''), email = ?, phone_number = ? WHERE id = ?::uuid";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customer.getName());
            ps.setString(2, customer.getCpf());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhoneNumber());
            ps.setString(5, customer.getId());

            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao atualizar customer.", e);
        }
    }

    public enum RemovalResult {
        DELETED,
        ARCHIVED
    }

    public RemovalResult deleteById(String id){
        String sql =
        "WITH removed AS (" +
        "    DELETE FROM customer WHERE id = ?::uuid " +
        "    RETURNING id, name, cpf, email, phone_number, purchase_count" +
        "), archived AS (" +
        "    INSERT INTO archived_customer " +
        "        (id, name, cpf, email, phone_number, purchase_count) " +
        "    SELECT id, name, cpf, email, phone_number, purchase_count " +
        "    FROM removed WHERE purchase_count > 0 " +
        "    RETURNING id" +
        ") " +
        "SELECT EXISTS (SELECT 1 FROM archived) AS was_archived FROM removed";

        try(Connection conn = ConnectionFactory.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
                
                ps.setString(1, id);
                
                try(ResultSet rs = ps.executeQuery()){
                    if(!rs.next()){
                        throw new IllegalArgumentException("Cliente ativo não encontrado.");
                    }

                    return rs.getBoolean("was_archived")? RemovalResult.ARCHIVED : RemovalResult.DELETED;
                }

        } catch (java.sql.SQLException e){
            throw new RuntimeException("Erro ao remover cliente.", e);
        }
    }

    public Customer findById(String id) {
        String sql =
            "SELECT id, name, cpf, email, phone_number, purchase_count " +
            "FROM customer WHERE id = ?::uuid";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
                return null;
            }

        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar customer por id.", e);
        }
    }

    public List<Customer> findArchived() {
        String sql =
            "SELECT id, name, cpf, email, phone_number, purchase_count FROM archived_customer ORDER BY name, id";

        List<Customer> customers = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Customer customer = map(rs);
                customer.deactivate();
                customers.add(customer);
            }

            return customers;
        } catch (java.sql.SQLException e) {
            throw new RuntimeException("Erro ao listar clientes arquivados.", e);
        }
    }

    public List<Customer> findAll() {
        String sql =
            "SELECT id, name, cpf, email, phone_number, purchase_count " +
            "FROM customer ORDER BY name, id";
        List<Customer> list = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) list.add(map(rs));
            return list;

        } catch (Exception e) {
            throw new RuntimeException("Erro ao listar customers.", e);
        }
    }

    public void resgisterPurchase(String custumerId){
        String sql = "UPDATE customer SET purchase_count = purchase_count + 1 WHERE id = ?::uuid";

        try (Connection conn = ConnectionFactory.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
                
                ps.setString(1, custumerId);

                if(ps.executeUpdate() == 0){
                    throw new IllegalArgumentException("Cliente attivo não encontrado");
                }

            } catch (java.sql.SQLException e){
                throw new RuntimeException("Erro ao registrar compra do cliente", e);
            }
    }

    private Customer map(ResultSet rs) throws java.sql.SQLException {
        return new Customer(
            rs.getString("id"),
            rs.getString("name"),
            rs.getString("cpf"),
            rs.getString("email"),
            rs.getString("phone_number"),
            rs.getInt("purchase_count")
        );
    }
}
