import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TesteConexao {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/empresa_a";
        String usuario = "root";
        String senha = "root"; // troque pela senha do MySQL do seu computador
        try (Connection conexao = DriverManager.getConnection(url, usuario, senha)) {
            if (conexao.isValid(2)) {
                System.out.println("Conectado ao banco empresa_a!");
            } else {
                System.out.println("A conexão não está ativa.");
            }
        } catch (SQLException e) {
            System.out.println("Falha na conexão: " + e.getMessage());
        }
    }
}