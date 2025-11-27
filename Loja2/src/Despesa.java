public class Despesa {

    private int codigo;
    private String nomeFornecedor;
    private double valor;

    // Construtor completo (usado ao listar do banco)
    public Despesa(int codigo, String nomeFornecedor, double valor) {
        this.codigo = codigo;
        this.nomeFornecedor = nomeFornecedor;
        this.valor = valor;
    }

    // Construtor para inserção (sem código, pois é AUTO_INCREMENT)
    public Despesa(String nomeFornecedor, double valor) {
        this.nomeFornecedor = nomeFornecedor;
        this.valor = valor;
    }

    // GETTERS e SETTERS
    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public String getNomeFornecedor() {
        return nomeFornecedor;
    }

    public void setNomeFornecedor(String nomeFornecedor) {
        this.nomeFornecedor = nomeFornecedor;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    @Override
    public String toString() {
        return "Despesa {" +
                "codigo=" + codigo +
                ", fornecedor='" + nomeFornecedor + '\'' +
                ", valor=" + valor +
                '}';
    }
}
