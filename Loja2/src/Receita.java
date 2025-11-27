import java.math.BigDecimal;

public class Receita {

    private int codigo;
    private BigDecimal total;
    private int quantidade;
    private int aveCodigo;

    // Construtor completo (usado ao listar do banco)
    public Receita(int codigo, BigDecimal total, int quantidade, int aveCodigo) {
        this.codigo = codigo;
        this.total = total;
        this.quantidade = quantidade;
        this.aveCodigo = aveCodigo;
    }

    // Construtor para inserção (sem REC_CODIGO, o banco gera)
    public Receita(BigDecimal total, int quantidade, int aveCodigo) {
        this.total = total;
        this.quantidade = quantidade;
        this.aveCodigo = aveCodigo;
    }

    // GETTERS e SETTERS
    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public int getAveCodigo() {
        return aveCodigo;
    }

    public void setAveCodigo(int aveCodigo) {
        this.aveCodigo = aveCodigo;
    }

    @Override
    public String toString() {
        return "Receita {" +
                "codigo=" + codigo +
                ", total=" + total +
                ", quantidade=" + quantidade +
                ", aveCodigo=" + aveCodigo +
                '}';
    }
}
