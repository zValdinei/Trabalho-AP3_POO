import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReceitaDAO {

    private Connection connection;

    public ReceitaDAO() {
        try {
            this.connection = ConexaoBanco.conectar();
        } catch (SQLException e) {
            System.out.println("Erro ao conectar: " + e.getMessage());
        }
    }

    public void inserir(Receita receita) {
        String sql = "INSERT INTO tbReceita (REC_TOTAL, REC_QUANTIDADE, AVE_CODIGO) VALUES (?, ?, ?)";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setBigDecimal(1, receita.getTotal());
            stmt.setInt(2, receita.getQuantidade());
            stmt.setInt(3, receita.getAveCodigo());
            stmt.execute();
            stmt.close();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir receita: " + e.getMessage());
        }
    }

    public List<Receita> listarTodos() {
        List<Receita> receitas = new ArrayList<>();
        String sql = "SELECT REC_CODIGO, REC_TOTAL, REC_QUANTIDADE, AVE_CODIGO FROM tbReceita";

        try {
            PreparedStatement stmt = connection.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Receita receita = new Receita(
                        rs.getInt("REC_CODIGO"),
                        rs.getBigDecimal("REC_TOTAL"),
                        rs.getInt("REC_QUANTIDADE"),
                        rs.getInt("AVE_CODIGO")
                );
                receitas.add(receita);
            }

            rs.close();
            stmt.close();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar receitas: " + e.getMessage());
        }

        return receitas;
    }
}
