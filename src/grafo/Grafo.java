package grafo;

import java.util.ArrayList;

public class Grafo {
    private ArrayList<Vertice> listaVertices;
    private ArrayList<Aresta> listaArestas;
    private ArrayList<Aresta>[][] matrizAdjacencia;

    public Grafo() {
        this.listaVertices = new ArrayList<>();
        this.listaArestas = new ArrayList<>();
        this.matrizAdjacencia = new ArrayList[0][0];
    }

    // ===================================
    // MÉTODOS DE ACESSO SIMPLIFICADO
    // ===================================

    public Vertice[] finalVertices(Aresta e) {
        validarAresta(e);
        return new Vertice[]{e.getOrigem(), e.getDestino()};
    }

    public Vertice oposto(Vertice v, Aresta e) {
        validarVertice(v);
        validarAresta(e);

        if (e.getOrigem() == v) {
            return e.getDestino();
        } else if (e.getDestino() == v) {
            return e.getOrigem();
        } else {
            throw new IllegalArgumentException("A aresta informada não é incidente ao vértice " + v);
        }
    }

    public boolean eAdjacente(Vertice v, Vertice w) {
        validarVertice(v);
        validarVertice(w);

        int i = v.getIndice();
        int j = w.getIndice();

        return !matrizAdjacencia[i][j].isEmpty() || !matrizAdjacencia[j][i].isEmpty();
    }

    public void substituir(Vertice v, Object x) {
        validarVertice(v);
        v.setValor(x);
    }

    public void substituir(Aresta e, Object x) {
        validarAresta(e);
        e.setValor(x);
    }

    public Vertice inserirVertice(Object o) {
        int antigoTamanho = listaVertices.size();
        int novoTamanho = antigoTamanho + 1;

        Vertice novoVertice = new Vertice(o, antigoTamanho);
        listaVertices.add(novoVertice);

        // Cria uma nova matriz com +1 linha e +1 coluna
        ArrayList<Aresta>[][] novaMatriz = new ArrayList[novoTamanho][novoTamanho];

        for (int i = 0; i < novoTamanho; i++) {
            for (int j = 0; j < novoTamanho; j++) {
                if (i < antigoTamanho && j < antigoTamanho) {
                    novaMatriz[i][j] = matrizAdjacencia[i][j];
                } else {
                    novaMatriz[i][j] = new ArrayList<>();
                }
            }
        }

        matrizAdjacencia = novaMatriz;
        return novoVertice;
    }

    public Aresta inserirAresta(Vertice v, Vertice w, Object o) {
        validarVertice(v);
        validarVertice(w);

        Aresta novaAresta = new Aresta(v, w, o, false);
        int i = v.getIndice();
        int j = w.getIndice();

        matrizAdjacencia[i][j].add(novaAresta);
        if (i != j) {
            matrizAdjacencia[j][i].add(novaAresta);
        }

        listaArestas.add(novaAresta);
        return novaAresta;
    }

    public Object removeVertice(Vertice v) {
        validarVertice(v);

        int idxRemover = v.getIndice();
        Object valorRemovido = v.getValor();

        // Remove todas as arestas ligadas a esse vértice
        ArrayList<Aresta> incidentes = arestasIncidentes(v);
        for (int i = 0; i < incidentes.size(); i++) {
            removeAresta(incidentes.get(i));
        }

        int novoTamanho = listaVertices.size() - 1;
        ArrayList<Aresta>[][] novaMatriz = new ArrayList[novoTamanho][novoTamanho];

        int novaLinha = 0;
        for (int i = 0; i < listaVertices.size(); i++) {
            if (i == idxRemover) continue;

            int novaColuna = 0;
            for (int j = 0; j < listaVertices.size(); j++) {
                if (j == idxRemover) continue;

                novaMatriz[novaLinha][novaColuna] = matrizAdjacencia[i][j];
                novaColuna++;
            }
            novaLinha++;
        }

        matrizAdjacencia = novaMatriz;

        // Remove da lista e reajusta os índices
        listaVertices.remove(idxRemover);
        for (int i = idxRemover; i < listaVertices.size(); i++) {
            listaVertices.get(i).setIndice(i);
        }

        v.setIndice(-1);
        return valorRemovido;
    }

    public Object removeAresta(Aresta e) {
        validarAresta(e);

        int i = e.getOrigem().getIndice();
        int j = e.getDestino().getIndice();

        matrizAdjacencia[i][j].remove(e);
        if (!e.eDirecionada() && i != j) {
            matrizAdjacencia[j][i].remove(e);
        }

        listaArestas.remove(e);
        return e.getValor();
    }

    // ======================================
    // MÉTODOS ITERADORES SIMPLIFICADOS
    // ======================================

    public ArrayList<Aresta> arestasIncidentes(Vertice v) {
        validarVertice(v);

        int idx = v.getIndice();
        ArrayList<Aresta> incidentes = new ArrayList<>();

        // Percorre a linha
        for (int j = 0; j < matrizAdjacencia.length; j++) {
            for (Aresta e : matrizAdjacencia[idx][j]) {
                if (!incidentes.contains(e)) {
                    incidentes.add(e);
                }
            }
        }

        // Percorre a coluna 
        for (int i = 0; i < matrizAdjacencia.length; i++) {
            for (Aresta e : matrizAdjacencia[i][idx]) {
                if (!incidentes.contains(e)) {
                    incidentes.add(e);
                }
            }
        }

        return incidentes;
    }

    public ArrayList<Vertice> vertices() {
        return new ArrayList<>(listaVertices);
    }

    public ArrayList<Aresta> arestas() {
        return new ArrayList<>(listaArestas);
    }

    // ==================================
    // MÉTODOS DO TAD GRAFO DIRIGIDO
    // ==================================

    public boolean eDirecionado(Aresta e) {
        validarAresta(e);
        return e.eDirecionada();
    }

    public Aresta inserirArestaDirecionada(Vertice v, Vertice w, Object o) {
        validarVertice(v);
        validarVertice(w);

        Aresta novaAresta = new Aresta(v, w, o, true);
        int i = v.getIndice();
        int j = w.getIndice();

        matrizAdjacencia[i][j].add(novaAresta);
        listaArestas.add(novaAresta);

        return novaAresta;
    }

    // =======================
    // MÉTODOS AUXILIARES
    // =======================

    private void validarVertice(Vertice v) {
        if (v == null || v.getIndice() < 0 || v.getIndice() >= listaVertices.size()
                || listaVertices.get(v.getIndice()) != v) {
            throw new IllegalArgumentException("O vértice informado não pertence a este grafo.");
        }
    }

    private void validarAresta(Aresta e) {
        if (e == null || !listaArestas.contains(e)) {
            throw new IllegalArgumentException("A aresta informada não pertence a este grafo.");
        }
    }

    public void imprimirMatriz() {
        System.out.println("\n--- Matriz de Adjacência (Qtd de Arestas) ---");
        System.out.print("\t");
        for (int i = 0; i < listaVertices.size(); i++) {
            System.out.print(listaVertices.get(i) + "\t");
        }
        System.out.println();

        for (int i = 0; i < listaVertices.size(); i++) {
            System.out.print(listaVertices.get(i) + "\t");
            for (int j = 0; j < listaVertices.size(); j++) {
                System.out.print(matrizAdjacencia[i][j].size() + "\t");
            }
            System.out.println();
        }
    }
}