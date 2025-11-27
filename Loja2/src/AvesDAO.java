import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AvesDAO {

    // Inserir nova ave
    public int inserir(Aves ave) {
        String sql = "INSERT INTO tbave (AVE_NOME, AVE_MATURIDADE, AVE_PRECO, AVE_QUANTIDADE) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, ave.getNome());
            ps.setString(2, ave.getMaturidade());
            ps.setDouble(3, ave.getPreco());
            ps.setInt(4, ave.getQuantidade());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    // Listar todas as aves
    public List<Aves> listarTodas() {
        List<Aves> lista = new ArrayList<>();
        String sql = "SELECT * FROM tbave ORDER BY AVE_CODIGO";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Aves(
                        rs.getInt("AVE_CODIGO"),
                        rs.getString("AVE_NOME"),
                        rs.getString("AVE_MATURIDADE"),
                        rs.getDouble("AVE_PRECO"),
                        rs.getInt("AVE_QUANTIDADE")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    // Buscar uma ave por ID
    public Aves buscarPorCodigo(int codigo) {
        String sql = "SELECT * FROM tbave WHERE AVE_CODIGO = ?";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, codigo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Aves(
                        rs.getInt("AVE_CODIGO"),
                        rs.getString("AVE_NOME"),
                        rs.getString("AVE_MATURIDADE"),
                        rs.getDouble("AVE_PRECO"),
                        rs.getInt("AVE_QUANTIDADE")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    // Atualizar estoque da ave
    public boolean atualizarQuantidade(int codigo, int novaQuantidade) {
        String sql = "UPDATE tbave SET AVE_QUANTIDADE = ? WHERE AVE_CODIGO = ?";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, novaQuantidade);
            ps.setInt(2, codigo);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Registrar receita ao vender
    public void registrarReceita(int aveCodigo, int quantidade, double total) {
        String sql = "INSERT INTO tbreceita (REC_TOTAL, REC_QUANTIDADE, AVE_CODIGO) VALUES (?, ?, ?)";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, total);
            ps.setInt(2, quantidade);
            ps.setInt(3, aveCodigo);

            ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Resumo do estoque
    public double calcularValorTotal() {
        String sql = "SELECT SUM(AVE_PRECO * AVE_QUANTIDADE) AS total FROM tbave";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getDouble("total");

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    public int calcularQuantidadeTotal() {
        String sql = "SELECT SUM(AVE_QUANTIDADE) AS total FROM tbave";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt("total");

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }
    
}
