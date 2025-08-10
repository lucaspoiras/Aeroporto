public class Aviao {
    int id;
    int tempoChegada;
    int combustivel; 

    public Aviao(int id, int tempoChegada, int combustivel) {
        this.id = id;
        this.tempoChegada = tempoChegada;
        this.combustivel = combustivel;
    }

    public int getId() {
        return id;
    }

    public int getCombustivel() {
        return combustivel;
    }

    public void diminuirCombustivel() {
        if (combustivel > 0) {
            combustivel--;
        }
    }

    public int getTempoChegada() {
        return tempoChegada;
    }
}