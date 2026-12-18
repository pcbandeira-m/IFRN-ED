package grafo;

import java.util.ArrayList;

public class Grafo {
    private ArrayList<Vertice> listaVertices;
    private ArrayList<Aresta> listaArestas;
    // Matriz de adjacência: cada célula é um ArrayList de Aresta (permite arestas paralelas)
    private ArrayList<ArrayList<ArrayList<Aresta>>> matrizAdjacencia;

    public Grafo() {
        this.listaVertices = new ArrayList<>();
        this.listaArestas = new ArrayList<>();
        this.matrizAdjacencia = new ArrayList<>();
    }

    // ===================================
    // MÉTODOS DE ACESSO SIMPLIFICADO
    // ===================================

    // Retorna um array armazenando os vértices finais da aresta e
    // (Sem Generics, não precisa de @SuppressWarnings("unchecked"))
    public Vertice[] finalVertices(Aresta e) {
        validarAresta(e);
        return new Vertice[]{e.getOrigem(), e.getDestino()};
    }

    // Retorna o vértice oposto de v em e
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

    // Retorna true se v e w são adjacentes
    public boolean eAdjacente(Vertice v, Vertice w) {
        validarVertice(v);
        validarVertice(w);

        int i = v.getIndice();
        int j = w.getIndice();

        boolean temDeVParaW = !matrizAdjacencia.get(i).get(j).isEmpty();
        boolean temDeWParaV = !matrizAdjacencia.get(j).get(i).isEmpty();

        return temDeVParaW || temDeWParaV;
    }

    // Substitui o elemento armazenado do vértice v com x
    public void substituir(Vertice v, Object x) {
        validarVertice(v);
        v.setValor(x);
    }

    // Substitui o elemento armazenado na aresta e com x
    public void substituir(Aresta e, Object x) {
        validarAresta(e);
        e.setValor(x);
    }

    // Insere e retorna um novo vértice armazenando o elemento o
    public Vertice inserirVertice(Object o) {
        int novoIndice = listaVertices.size();
        Vertice novoVertice = new Vertice(o, novoIndice);
        listaVertices.add(novoVertice);

        // Adiciona uma nova coluna (célula vazia) em todas as linhas já existentes
        for (int i = 0; i < matrizAdjacencia.size(); i++) {
            matrizAdjacencia.get(i).add(new ArrayList<>());
        }

        // Cria a nova linha com tamanho igual ao novo número de vértices
        ArrayList<ArrayList<Aresta>> novaLinha = new ArrayList<>();
        for (int i = 0; i < listaVertices.size(); i++) {
            novaLinha.add(new ArrayList<>());
        }
        matrizAdjacencia.add(novaLinha);

        return novoVertice;
    }

    // Insere e retorna uma nova aresta não-dirigida (v, w) armazenando o elemento o
    public Aresta inserirAresta(Vertice v, Vertice w, Object o) {
        validarVertice(v);
        validarVertice(w);

        Aresta novaAresta = new Aresta(v, w, o, false);
        int i = v.getIndice();
        int j = w.getIndice();

        matrizAdjacencia.get(i).get(j).add(novaAresta);

        // Espelha em [j][i] se não for laço
        if (i != j) {
            matrizAdjacencia.get(j).get(i).add(novaAresta);
        }

        listaArestas.add(novaAresta);
        return novaAresta;
    }

    // Remove o vértice v (e todas as arestas incidentes) e retorna o elemento armazenado em v
    public Object removeVertice(Vertice v) {
        validarVertice(v);

        int indiceRemover = v.getIndice();
        Object valorRemovido = v.getValor();

        // 1. Remove todas as arestas incidentes ao vértice v
        ArrayList<Aresta> incidentes = arestasIncidentes(v);
        for (int i = 0; i < incidentes.size(); i++) {
            removeAresta(incidentes.get(i));
        }

        // 2. Remove a linha correspondente na matriz
        matrizAdjacencia.remove(indiceRemover);

        // 3. Remove a coluna correspondente em todas as linhas restantes
        for (int i = 0; i < matrizAdjacencia.size(); i++) {
            matrizAdjacencia.get(i).remove(indiceRemover);
        }

        // 4. Remove o vértice da lista e atualiza os índices dos demais
        listaVertices.remove(indiceRemover);
        for (int i = indiceRemover; i < listaVertices.size(); i++) {
            listaVertices.get(i).setIndice(i);
        }

        // Invalida o índice do vértice removido
        v.setIndice(-1);

        return valorRemovido;
    }

    // Remove a aresta e, retornando o elemento armazenado
    public Object removeAresta(Aresta e) {
        validarAresta(e);

        int i = e.getOrigem().getIndice();
        int j = e.getDestino().getIndice();

        matrizAdjacencia.get(i).get(j).remove(e);

        // Se for não-dirigida e não for laço, remove também da célula espelhada
        if (!e.eDirecionada() && i != j) {
            matrizAdjacencia.get(j).get(i).remove(e);
        }

        listaArestas.remove(e);
        return e.getValor();
    }

    // ====================================
    // MÉTODOS ITERADORES SIMPLIFICADOS
    // ====================================

    // Retorna uma coleção de todas as arestas incidentes ao vértice v
    public ArrayList<Aresta> arestasIncidentes(Vertice v) {
        validarVertice(v);

        int indice = v.getIndice();
        ArrayList<Aresta> incidentes = new ArrayList<>();

        // Percorre a linha do vértice v (arestas saindo de v e não-dirigidas)
        for (int j = 0; j < matrizAdjacencia.get(indice).size(); j++) {
            ArrayList<Aresta> celula = matrizAdjacencia.get(indice).get(j);
            for (int k = 0; k < celula.size(); k++) {
                Aresta e = celula.get(k);
                if (!incidentes.contains(e)) {
                    incidentes.add(e);
                }
            }
        }

        // Percorre a coluna do vértice v (arestas direcionadas chegando em v)
        for (int i = 0; i < matrizAdjacencia.size(); i++) {
            ArrayList<Aresta> celula = matrizAdjacencia.get(i).get(indice);
            for (int k = 0; k < celula.size(); k++) {
                Aresta e = celula.get(k);
                if (!incidentes.contains(e)) {
                    incidentes.add(e);
                }
            }
        }

        return incidentes;
    }

    // Retorna uma coleção de todos os vértices no grafo
    public ArrayList<Vertice> vertices() {
        return new ArrayList<>(listaVertices);
    }

    // Retorna uma coleção de todas as arestas no grafo
    public ArrayList<Aresta> arestas() {
        return new ArrayList<>(listaArestas);
    }

    // =================================
    // MÉTODOS DO TAD GRAFO DIRIGIDO
    // =================================

    // Testa se a aresta é direcionada
    public boolean eDirecionado(Aresta e) {
        validarAresta(e);
        return e.eDirecionada();
    }

    // Insere uma nova aresta dirigida com origem em v e destino em w armazenando o elemento o
    public Aresta inserirArestaDirecionada(Vertice v, Vertice w, Object o) {
        validarVertice(v);
        validarVertice(w);

        Aresta novaAresta = new Aresta(v, w, o, true);
        int i = v.getIndice();
        int j = w.getIndice();

        // Por ser dirigida, é inserida apenas em [origem][destino]
        matrizAdjacencia.get(i).get(j).add(novaAresta);
        listaArestas.add(novaAresta);

        return novaAresta;
    }

    // ======================
    // MÉTODOS AUXILIARES
    // ======================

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
                System.out.print(matrizAdjacencia.get(i).get(j).size() + "\t");
            }
            System.out.println();
        }
    }
}