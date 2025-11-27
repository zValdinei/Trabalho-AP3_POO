import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CompraDAO {

    // Inserir nova compra
    public int inserir(Compra compra) {
        String sql = "INSERT INTO tbcompra (DES_CODIGO, AVE_CODIGO) VALUES (?, ?)";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, compra.getDesCodigo());
            ps.setInt(2, compra.getAveCodigo());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            System.out.println("Erro ao registrar compra.");
            e.printStackTrace();
        }

        return -1;
    }


    // Listar todas as compras
    public List<Compra> listarTodas() {
        List<Compra> lista = new ArrayList<>();
        String sql = "SELECT * FROM tbcompra ORDER BY COM_CODIGO";

        try (Connection conn = ConexaoBanco.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Compra(
                        rs.getInt("COM_CODIGO"),
                        rs.getInt("DES_CODIGO"),
                        rs.getInt("AVE_CODIGO")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }
    
    
}
