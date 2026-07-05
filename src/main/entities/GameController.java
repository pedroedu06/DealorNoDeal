import java.util.*;
import java.util.stream.Collectors;

public class GameController {
    private Map<Integer, Double> maletas;
    private int initialBriefcase;
    double[] winPrices = {0.01, 0.50, 1, 5, 10, 25, 50, 75, 100, 200, 300, 400, 500,
            750, 1000, 5000, 10000, 25000, 50000,
            75000, 100000, 200000, 300000, 400000, 500000, 1000000};
    Scanner sc = new Scanner(System.in);


    public int getInitialBriefcase() {
        return initialBriefcase;
    }

    public void setInitialBriefcase(int initialBriefcase) {
        this.initialBriefcase = initialBriefcase;
    }

    public void setMaletas(Map<Integer, Double> maletas) {
        this.maletas = maletas;
    }

    public void maletasChosed() {
        List<Double> winPricesEmbaralhado = Arrays.stream(winPrices)
                .boxed()
                .collect(Collectors.toList());

        Collections.shuffle(winPricesEmbaralhado);

        maletas = new LinkedHashMap<>();

        for(int i = 0; i < winPricesEmbaralhado.size(); i++) {
            int numMaletas = i + 1;
            double valorMaleta = winPricesEmbaralhado.get(i);
            maletas.put(numMaletas, valorMaleta);
        }

        setMaletas(maletas);
    }

    public Map<Integer, Double> getMaletas(){
        return maletas;
    }

    public void showPainel() {
        System.out.println("=== Maletas disponíveis ===");
        System.out.println(maletas.keySet());

        System.out.println("=== Valores ainda em jogo ===");
        List<Double> valores = new ArrayList<>(maletas.values());
        Collections.sort(valores);
        for (double valor : valores) {
            System.out.printf("$%.2f%n", valor);
        }
    }


    public void openCase(int alvo) {
        int abertas = 0;

        while (abertas < alvo) {
            System.out.print("Escolha uma maleta: ");
            int escolha = sc.nextInt();

            if (escolha < 1 || escolha > 26) {
                System.out.println("Escolha uma maleta entre 1 e 26");
                continue;
            }

            if (escolha == getInitialBriefcase()){
                System.out.println("Essa é a sua maleta inicial, escolha outra");
                continue;
            }

            if (!maletas.containsKey(escolha)) {
                System.out.println("Essa maleta já foi aberta, escolha outra");
                continue;
            }

            double realValue = maletas.get(escolha);
            System.out.println("A Maleta " + escolha + " continha: $" + realValue);
            maletas.remove(escolha);
            showPainel();
            abertas++;
        }
    }

    public double bankCalculatedReport(int actualRound) {
        double sum = 0;
        for (double value : maletas.values()){
            sum += value;
        }
        int malets = maletas.size();

        double media = sum / malets;

        double factor = 0.1 + (actualRound * 0.05);
        if (factor > 0.9) factor = 0.9;

        return media * factor;
    }

    public boolean dealorNotDeal(double offer) {
        System.out.println("O telefone toca...");

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("O banco ofereceu $" + String.format("%.2f", offer));
        System.out.print("Deal or Not Deal? (S/N): ");
        String resposta = sc.next();

        return resposta.equalsIgnoreCase("S");
    }

    public int getAnotherBriefcase() {
        for (int key : maletas.keySet()) {
            if (key != getInitialBriefcase()){
                return key;
            }
        }
        return -1;
    }


    public void iniciarJogo() {
        maletasChosed();
        boolean initiatedGame = false;

        while (!initiatedGame) {
            int maletaIncial;
            while (true) {
                System.out.println("BEM VINDO AO DEAL OR NO DEAL!");

                System.out.println("====================================\n" +
                                            "DEAL OR NO DEAL\n" +
                                   "====================================");

                System.out.println("Escolha a maleta inicial: ");
                maletaIncial = sc.nextInt();

                if (maletaIncial < 1 || maletaIncial > 26) {
                    System.out.println("Escolha uma maleta entre 1 - 26");
                    continue;
                }
                break;
            }
            setInitialBriefcase(maletaIncial);

            for (int i = 6; i > 1; i--) {
                openCase(i);
                double offer = bankCalculatedReport(i);
                boolean accept = dealorNotDeal(offer);
                if (accept) {
                    System.out.println("Parabens! voce ficou com: $" + String.format("%.2f", offer) + " fim de jogo!");
                    initiatedGame = true;
                    break;
                }
            }

            if (!initiatedGame) {
                while (getMaletas().size() > 2) {
                    openCase(1);
                    double offer = bankCalculatedReport(6);
                    boolean accept = dealorNotDeal(offer);
                    if (accept) {
                        System.out.println("Parabens! voce ficou com: $" + String.format("%.2f", offer) + " fim de jogo!");
                        initiatedGame = true;
                        break;
                    }
                }
            }

            if (!initiatedGame) {
                int anotherBrifcase = getAnotherBriefcase();

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                System.out.println("Restou a sua maleta ("
                        + getInitialBriefcase()
                        +  ") e a maleta "
                        + anotherBrifcase
                        + ". Deseja trocar? (S/N)");

                String res = sc.next();
                if (res.equalsIgnoreCase("S")) {
                    setInitialBriefcase(anotherBrifcase);
                }

                double valorFinal = maletas.get(getInitialBriefcase());
                System.out.println("Você ficou com: R$" + String.format("%.2f", valorFinal));
                initiatedGame = true;
            }
        }
    }


}

