
public class Fila {
    private Aviao[] elementos;
    private int tamanho;
    private int capacidade;

    public Fila(int capacidade) {
        this.capacidade = capacidade;
        this.elementos = new Aviao[capacidade];
        this.tamanho = 0;
    }

    public boolean estaVazia() {
        return tamanho == 0;
    }

    public boolean estaCheia() {
        return tamanho == capacidade;
    }

    public void enfileirar(Aviao aviao) {
        if (estaCheia()) return;
        elementos[tamanho++] = aviao;
    }

    public Aviao desenfileirar() {
        if (estaVazia()) return null;
        Aviao removido = elementos[0];
        for (int i = 1; i < tamanho; i++) {
            elementos[i - 1] = elementos[i];
        }
        tamanho--;
        return removido;
    }

    public Aviao getPrimeiro() {
        if (estaVazia()) return null;
        return elementos[0];
    }

    public int getTamanho() {
        return tamanho;
    }

    public void diminuirCombustivelTodos() {
        for (int i = 0; i < tamanho; i++) {
            elementos[i].diminuirCombustivel();
        }
    }

    public Aviao getElemento(int index) {
        if (index < 0 || index >= tamanho) return null;
        return elementos[index];
    }

    public void exibir(String nomeFila) {
        System.out.print(nomeFila + " [");
        for (int i = 0; i < tamanho; i++) {
            Aviao a = elementos[i];
            if (a.getCombustivel() > 0)
                System.out.print("ID:" + a.getId() + "(C:" + a.getCombustivel() + ")");
            else
                System.out.print("ID:" + a.getId() + "(EMERG)");
            if (i < tamanho - 1) System.out.print(", ");
        }
        System.out.println("]");
    }
}