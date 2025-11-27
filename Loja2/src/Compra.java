public class Compra {
    private int codigo;
    private int desCodigo;
    private int aveCodigo;

    public Compra() {}

    public Compra(int codigo, int desCodigo, int aveCodigo) {
        this.codigo = codigo;
        this.desCodigo = desCodigo;
        this.aveCodigo = aveCodigo;
    }

    public Compra(int desCodigo, int aveCodigo) {
        this.desCodigo = desCodigo;
        this.aveCodigo = aveCodigo;
    }

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }

    public int getDesCodigo() { return desCodigo; }
    public void setDesCodigo(int desCodigo) { this.desCodigo = desCodigo; }

    public int getAveCodigo() { return aveCodigo; }
    public void setAveCodigo(int aveCodigo) { this.aveCodigo = aveCodigo; }
}
