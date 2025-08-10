
import java.util.Random;

public class Aeroporto {

    private Fila[] prateleirasPista1; 
    private Fila[] prateleirasPista2; 
    private Fila[] filasDecolagem;    
    private int tick;

    private int idPouso;   
    private int idDecolagem; 

    private Random random;

    private int totalTempoEsperaPouso;
    private int totalAvioesPousados;

    private int totalTempoEsperaDecolagem;
    private int totalAvioesDecolados;

    private int avioesQueCaíram;

    public Aeroporto() {
        prateleirasPista1 = new Fila[2];
        prateleirasPista2 = new Fila[2];
        filasDecolagem = new Fila[3];

        for (int i = 0; i < 2; i++) {
            prateleirasPista1[i] = new Fila(100);
            prateleirasPista2[i] = new Fila(100);
        }

        for (int i = 0; i < 3; i++) {
            filasDecolagem[i] = new Fila(100);
        }

        tick = 0;
        idPouso = 1;      
        idDecolagem = 2;  

        random = new Random();

        totalTempoEsperaPouso = 0;
        totalAvioesPousados = 0;
        totalTempoEsperaDecolagem = 0;
        totalAvioesDecolados = 0;
        avioesQueCaíram = 0;
    }

    private void adicionarPousoAviao(Aviao aviao) {
        int pistaEscolhida = random.nextBoolean() ? 1 : 2;
        Fila[] prateleiras = pistaEscolhida == 1 ? prateleirasPista1 : prateleirasPista2;

        int menorFila = 0;
        if (prateleiras[1].getTamanho() < prateleiras[0].getTamanho()) {
            menorFila = 1;
        }

        prateleiras[menorFila].enfileirar(aviao);
    }

    private void adicionarDecolagemAviao(Aviao aviao) {
        int menorFila = 0;
        for (int i = 1; i < filasDecolagem.length; i++) {
            if (filasDecolagem[i].getTamanho() < filasDecolagem[menorFila].getTamanho()) {
                menorFila = i;
            }
        }
        filasDecolagem[menorFila].enfileirar(aviao);
    }

    private void gerarAviões() {
        int novosPousos = random.nextInt(4);   
        for (int i = 0; i < novosPousos; i++) {
            int combustivel = random.nextInt(20) + 1; 
            Aviao aviaoPouso = new Aviao(idPouso, tick, combustivel);
            adicionarPousoAviao(aviaoPouso);
            idPouso += 2;
        }

        int novasDecolagens = random.nextInt(4);
        for (int i = 0; i < novasDecolagens; i++) {
            Aviao aviaoDecolagem = new Aviao(idDecolagem, tick, 0);
            adicionarDecolagemAviao(aviaoDecolagem);
            idDecolagem += 2;
        }
    }

    private int contarEmergencias() {
        int emergencias = 0;

        for (Fila fila : prateleirasPista1) {
            fila.diminuirCombustivelTodos();
        }
        for (Fila fila : prateleirasPista2) {
            fila.diminuirCombustivelTodos();
        }

        for (Fila fila : prateleirasPista1) {
            for (int i = 0; i < fila.getTamanho(); i++) {
                Aviao a = fila.getElemento(i);
                if (a != null && a.getCombustivel() == 0) {
                    emergencias++;
                }
            }
        }
        for (Fila fila : prateleirasPista2) {
            for (int i = 0; i < fila.getTamanho(); i++) {
                Aviao a = fila.getElemento(i);
                if (a != null && a.getCombustivel() == 0) {
                    emergencias++;
                }
            }
        }

        return emergencias;
    }

    private void processarEmergencias(boolean[] pistasUsadas) {
        int emergencias = contarEmergencias();
        if (emergencias == 0) {
            return;
        }

        int emergenciasRestantes = emergencias;

        if (!pistasUsadas[2]) {
            boolean pousou = pousarAviaoEmergenciaNaFila(prateleirasPista1, prateleirasPista2);
            if (pousou) {
                pistasUsadas[2] = true;
                emergenciasRestantes--;
            }
        }

        for (int i = 0; i < 2; i++) { 
            if (emergenciasRestantes <= 0) {
                break;
            }
            if (!pistasUsadas[i]) {
                boolean pousou = pousarAviaoEmergenciaNaFila(i == 0 ? prateleirasPista1 : prateleirasPista2);
                if (pousou) {
                    pistasUsadas[i] = true;
                    emergenciasRestantes--;
                }
            }
        }
    }

    private boolean pousarAviaoEmergenciaNaFila(Fila[]... prateleirasList) {
        for (Fila[] prateleiras : prateleirasList) {
            for (Fila fila : prateleiras) {
                if (!fila.estaVazia()) {
                    Aviao primeiro = fila.getPrimeiro();
                    if (primeiro.getCombustivel() == 0) {
                        pousarAviao(fila.desenfileirar());
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean pousarAviaoEmergenciaNaFila(Fila[] prateleiras) {
        for (Fila fila : prateleiras) {
            if (!fila.estaVazia()) {
                Aviao primeiro = fila.getPrimeiro();
                if (primeiro.getCombustivel() == 0) {
                    pousarAviao(fila.desenfileirar());
                    return true;
                }
            }
        }
        return false;
    }

    private void pousarAviao(Aviao aviao) {
        int tempoEspera = tick - aviao.getTempoChegada();
        totalTempoEsperaPouso += tempoEspera;
        totalAvioesPousados++;
        if (aviao.getCombustivel() == 0) {
            avioesQueCaíram++;
            System.out.println("ATENÇÃO! Avião ID " + aviao.getId() + " aterrissou SEM combustível (queda evitada).");
        } else {
            System.out.println("Avião ID " + aviao.getId() + " pousou normalmente.");
        }
    }

    private void decolarAviao(Fila fila) {
        Aviao aviao = fila.desenfileirar();
        if (aviao == null) {
            return;
        }
        int tempoEspera = tick - aviao.getTempoChegada();
        totalTempoEsperaDecolagem += tempoEspera;
        totalAvioesDecolados++;
        System.out.println("Avião ID " + aviao.getId() + " decolou.");
    }

    private void processarPousosEDecolagens(boolean[] pistasUsadas) {
        for (int i = 0; i < 2; i++) {
            if (pistasUsadas[i]) {
                continue;
            }

            boolean pousou = pousarAviaoNormalNaPista(i);
            if (!pousou) {
                if (!filasDecolagem[i].estaVazia()) {
                    decolarAviao(filasDecolagem[i]);
                    pistasUsadas[i] = true;
                }
            } else {
                pistasUsadas[i] = true;
            }
        }

        if (!pistasUsadas[2] && !filasDecolagem[2].estaVazia()) {
            decolarAviao(filasDecolagem[2]);
            pistasUsadas[2] = true;
        }
    }

    private boolean pousarAviaoNormalNaPista(int pistaIndex) {
        Fila[] prateleiras = pistaIndex == 0 ? prateleirasPista1 : prateleirasPista2;

        for (Fila fila : prateleiras) {
            if (!fila.estaVazia()) {
                Aviao primeiro = fila.getPrimeiro();
                if (primeiro.getCombustivel() > 0) {
                    pousarAviao(fila.desenfileirar());
                    return true;
                }
            }
        }
        return false;
    }

    private void exibirFilas() {
        System.out.println("\n=== Estado das filas no tick " + tick + " ===");

        for (int i = 0; i < 2; i++) {
            prateleirasPista1[i].exibir("Pouso Pista 1 - Fila " + (i + 1));
        }
        for (int i = 0; i < 2; i++) {
            prateleirasPista2[i].exibir("Pouso Pista 2 - Fila " + (i + 1));
        }
        for (int i = 0; i < 3; i++) {
            filasDecolagem[i].exibir("Decolagem Pista " + (i + 1));
        }

        System.out.println("\nEstatísticas até agora:");
        System.out.printf("Tempo médio espera pouso: %.2f\n",
                totalAvioesPousados == 0 ? 0 : (double) totalTempoEsperaPouso / totalAvioesPousados);
        System.out.printf("Tempo médio espera decolagem: %.2f\n",
                totalAvioesDecolados == 0 ? 0 : (double) totalTempoEsperaDecolagem / totalAvioesDecolados);
        System.out.println("Aviões que aterrissaram sem combustível: " + avioesQueCaíram);
    }

    public void proximoTick() {
        tick++;
        System.out.println("\n--- Tick " + tick + " ---");

        gerarAviões();

        int emergencias = contarEmergencias();
        if (emergencias > 0) {
            System.out.println("Emergências detectadas: " + emergencias);
        }

        boolean[] pistasUsadas = new boolean[3]; 

        processarEmergencias(pistasUsadas);

        processarPousosEDecolagens(pistasUsadas);

        exibirFilas();
    }

}
