public class Aves {
    private int codigo;
    private String nome;
    private String maturidade;
    private double preco;
    private int quantidade;

    public Aves(int codigo, String nome, String maturidade, double preco, int quantidade) {
        this.codigo = codigo;
        this.nome = nome;
        this.maturidade = maturidade;
        this.preco = preco;
        this.quantidade = quantidade;
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getMaturidade() { return maturidade; }
    public double getPreco() { return preco; }
    public int getQuantidade() { return quantidade; }

    public void setNome(String nome) { this.nome = nome; }
    public void setMaturidade(String maturidade) { this.maturidade = maturidade; }
    public void setPreco(double preco) { this.preco = preco; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    
    @Override
    public String toString() {
        return "Código: " + codigo +
               " | Nome: " + nome +
               " | Maturidade: " + maturidade +
               " | Preço: R$ " + preco +
               " | Quantidade: " + quantidade;
    }
}