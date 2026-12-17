package grafo;

public class Vertice<V> {
    private V valor;
    private int índice; // Posição (linha/coluna) na matriz de adjacência

    public Vertice(V valor, int índice) {
        this.valor = valor;
        this.índice = índice;
    }

    public V getValor() {
        return valor;
    }

    public void setValor(V valor) {
        this.valor = valor;
    }

    // Métodos internos (visibilidade de pacote) para o Grafo gerenciar o índice
    int getÍndice() {
        return índice;
    }

    void setÍndice(int índice) {
        this.índice = índice;
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}