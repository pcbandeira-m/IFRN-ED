package grafo;

// Considerando o grafo multivalorado, coleguinha
public class Aresta {
    private Object valor;
    private Vertice origem;
    private Vertice destino;
    private boolean direcionada;

    public Aresta(Vertice origem, Vertice destino, Object valor, boolean direcionada) {
        this.origem = origem;
        this.destino = destino;
        this.valor = valor;
        this.direcionada = direcionada;
    }

    public Object getValor() {
        return valor;
    }

    public void setValor(Object valor) {
        this.valor = valor;
    }

    public Vertice getOrigem() {
        return origem;
    }

    public Vertice getDestino() {
        return destino;
    }

    public boolean eDirecionada() {
        return direcionada;
    }

    @Override
    public String toString() {
        String seta = direcionada ? " -> " : " -- ";
        return origem + seta + destino + " [" + valor + "]";
    }
}