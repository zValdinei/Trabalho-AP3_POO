import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DespesaDAO {

    private Connection connection;

    public DespesaDAO() {
        try {
            this.connection = ConexaoBanco.conectar();
        } catch (SQLException e) {
            System.out.println("Erro ao conectar: " + e.getMessage());
        }
    }

    public void inserir(Despesa despesa) {
        String sql = "INSERT INTO tbdespesa (DES_NOME_FORNECEDOR, DES_VALOR) VALUES (?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, despesa.getNomeFornecedor());
            stmt.setDouble(2, despesa.getValor());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Erro ao inserir despesa: " + e.getMessage());
        }
    }

    public ArrayList<Despesa> listar() {
        ArrayList<Despesa> lista = new ArrayList<>();
        String sql = "SELECT * FROM tbdespesa";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Despesa(
                        rs.getInt("DES_CODIGO"),
                        rs.getString("DES_NOME_FORNECEDOR"),
                        rs.getDouble("DES_VALOR")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Erro ao listar despesas: " + e.getMessage());
        }
        return lista;
    }
}
