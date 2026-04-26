import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {

    private Connection connection;

    public ClientDAO(Connection connection) {
        this.connection = connection;
    }

    public boolean addClient(Client client) {
        String sql = "INSERT INTO Client (ClientName, Phone, Address, Email) VALUES (?, ?, ?, ?)";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, client.getClientName());
            stmt.setString(2, client.getPhone());
            stmt.setString(3, client.getAddress());
            stmt.setString(4, client.getEmail());

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateClient(Client client) {
        String sql = "UPDATE Client SET ClientName = ?, Phone = ?, Address = ?, Email = ? WHERE ClientID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, client.getClientName());
            stmt.setString(2, client.getPhone());
            stmt.setString(3, client.getAddress());
            stmt.setString(4, client.getEmail());
            stmt.setInt(5, client.getClientID());

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteClient(int clientID) {
        String sql = "DELETE FROM Client WHERE ClientID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, clientID);

            int rows = stmt.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT ClientID, ClientName, Phone, Address, Email FROM Client ORDER BY ClientID";

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Client client = new Client();
                client.setClientID(rs.getInt("ClientID"));
                client.setClientName(rs.getString("ClientName"));
                client.setPhone(rs.getString("Phone"));
                client.setAddress(rs.getString("Address"));
                client.setEmail(rs.getString("Email"));
                clients.add(client);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return clients;
    }

    public Client getClientById(int clientID) {
        String sql = "SELECT ClientID, ClientName, Phone, Address, Email FROM Client WHERE ClientID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, clientID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Client client = new Client();
                client.setClientID(rs.getInt("ClientID"));
                client.setClientName(rs.getString("ClientName"));
                client.setPhone(rs.getString("Phone"));
                client.setAddress(rs.getString("Address"));
                client.setEmail(rs.getString("Email"));
                return client;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Client> searchClients(String searchTerm) {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT ClientID, ClientName, Phone, Address, Email FROM Client " +
                     "WHERE ClientName LIKE ? OR Email LIKE ? OR Address LIKE ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            String pattern = "%" + searchTerm + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Client client = new Client();
                client.setClientID(rs.getInt("ClientID"));
                client.setClientName(rs.getString("ClientName"));
                client.setPhone(rs.getString("Phone"));
                client.setAddress(rs.getString("Address"));
                client.setEmail(rs.getString("Email"));
                clients.add(client);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return clients;
    }

    public int getClientCount() {
        String sql = "SELECT COUNT(*) FROM Client";

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public boolean clientExists(int clientID) {
        String sql = "SELECT COUNT(*) FROM Client WHERE ClientID = ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, clientID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean emailExists(String email, int excludeClientID) {
        String sql = "SELECT COUNT(*) FROM Client WHERE Email = ? AND ClientID != ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setInt(2, excludeClientID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public List<Client> getClientsByCountry(String country) {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT ClientID, ClientName, Phone, Address, Email FROM Client WHERE Address LIKE ?";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, "%" + country + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Client client = new Client();
                client.setClientID(rs.getInt("ClientID"));
                client.setClientName(rs.getString("ClientName"));
                client.setPhone(rs.getString("Phone"));
                client.setAddress(rs.getString("Address"));
                client.setEmail(rs.getString("Email"));
                clients.add(client);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return clients;
    }
}