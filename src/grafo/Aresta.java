package grafo;

public class Aresta<V, E> {
    private E valor;
    private Vertice<V> origem;
    private Vertice<V> destino;
    private boolean direcionada;

    public Aresta(Vertice<V> origem, Vertice<V> destino, E valor, boolean direcionada) {
        this.origem = origem;
        this.destino = destino;
        this.valor = valor;
        this.direcionada = direcionada;
    }

    public E getValor() {
        return valor;
    }

    public void setValor(E valor) {
        this.valor = valor;
    }

    public Vertice<V> getOrigem() {
        return origem;
    }

    public Vertice<V> getDestino() {
        return destino;
    }

    public boolean éDirecionada() {
        return direcionada;
    }

    @Override
    public String toString() {
        String seta = direcionada ? " -> " : " -- ";
        return origem + seta + destino + " [" + valor + "]";
    }
}