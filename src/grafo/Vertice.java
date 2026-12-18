package grafo;

public class Vertice {
    private Object valor;
    private int indice; // Posição (linha/coluna) na matriz de adjacência

    public Vertice(Object valor, int indice) {
        this.valor = valor;
        this.indice = indice;
    }

    public Object getValor() {
        return valor;
    }

    public void setValor(Object valor) {
        this.valor = valor;
    }

    public int getIndice() {
        return indice;
    }

    public void setIndice(int indice) {
        this.indice = indice;
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}