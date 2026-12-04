import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {
    // C — Create: cadastra um produto novo
    public void inserir(Produto p) throws SQLException {
        String sql = "INSERT INTO produto (codigo, descricao, preco, estoque) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = Conexao.getConexao();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getDescricao());
            ps.setDouble(3, p.getPreco());
            ps.setInt(4, p.getEstoque());
            ps.executeUpdate();
        }
    }

    // R — Read: devolve todos os produtos, em ordem de código
    public List<Produto> listar() throws SQLException {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, descricao, preco, estoque "
                + "FROM produto ORDER BY codigo";
        try (Connection con = Conexao.getConexao();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Produto p = new Produto(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("descricao"),
                        rs.getDouble("preco"),
                        rs.getInt("estoque"));
                lista.add(p);
            }
        }
        return lista;
    }

    // R — Read: devolve o produto que possui o código informado
    public Produto buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT id, codigo, descricao, preco, estoque "
                + "FROM produto WHERE codigo = ?";
        try (Connection con = Conexao.getConexao();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Produto(
                            rs.getInt("id"),
                            rs.getString("codigo"),
                            rs.getString("descricao"),
                            rs.getDouble("preco"),
                            rs.getInt("estoque"));
                }
            }
        }
        return null;
    }

    // U — Update: altera descrição, preço e estoque do produto com este id
    public int atualizar(Produto p) throws SQLException {
        String sql = "UPDATE produto SET descricao = ?, preco = ?, estoque = ? "
                + "WHERE id = ?";
        try (Connection con = Conexao.getConexao();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getDescricao());
            ps.setDouble(2, p.getPreco());
            ps.setInt(3, p.getEstoque());
            ps.setInt(4, p.getId());
            return ps.executeUpdate(); // quantas linhas foram alteradas
        }
    }

    // D — Delete: exclui o produto com este id
    public int excluir(int id) throws SQLException {
        String sql = "DELETE FROM produto WHERE id = ?";
        try (Connection con = Conexao.getConexao();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate(); // quantas linhas foram excluídas
        }
    }

    // R — Read: devolve produtos com estoque menor que o limite
    public List<Produto> listarEstoqueBaixo(int limite) throws SQLException {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, descricao, preco, estoque "
                + "FROM produto WHERE estoque < ? ORDER BY estoque ASC";
        try (Connection con = Conexao.getConexao();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produto p = new Produto(
                            rs.getInt("id"),
                            rs.getString("codigo"),
                            rs.getString("descricao"),
                            rs.getDouble("preco"),
                            rs.getInt("estoque"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    // R — Read: devolve o valor total dos produtos em estoque
    public double valorTotalEstoque() throws SQLException {
        String sql = "SELECT SUM(preco * estoque) AS total FROM produto";
        try (Connection con = Conexao.getConexao();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("total");
            }
        }
        return 0.0;
    }

    // R — Read: devolve produtos cuja descrição contém o trecho informado
    public List<Produto> buscarPorDescricao(String trecho) throws SQLException {
        List<Produto> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, descricao, preco, estoque "
                + "FROM produto WHERE descricao LIKE ? ORDER BY codigo";
        try (Connection con = Conexao.getConexao();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + trecho + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produto p = new Produto(
                            rs.getInt("id"),
                            rs.getString("codigo"),
                            rs.getString("descricao"),
                            rs.getDouble("preco"),
                            rs.getInt("estoque"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }
}
