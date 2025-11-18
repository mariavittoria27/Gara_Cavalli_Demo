
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.*; // Per JFileChooser


public class GaraCavalli {

    /** Nome del cavallo vincitore della corsa. */
    static String first;

    /**
     * Metodo principale che gestisce l'interazione con l'utente e le varie opzioni del menu.
     *
     * @param args argomenti della riga di comando (non utilizzati)
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean x = true;
        ArrayList<Cavallo> horses = new ArrayList<>();
        int condition;

        while (x) {
            System.out.println("__________________________________________________________________________");
            System.out.println("1.Inserisci il nome del cavallo \n2.Inserisci lo sleep \n3.Inizia la corsa!\n4.Azzoppa un cavallo\n5.Esci");
            System.out.println("Inserisci l'opzione:");
            condition = scanner.nextInt();
            scanner.nextLine();

            switch (condition) {
                case 1:
                    // Inserisce un nuovo cavallo nella lista
                    System.out.println("Inserisci il nome del cavallo:");
                    String horseName = scanner.nextLine();
                    horses.add(new Cavallo(horseName));
                    break;

                case 2:
                    // Imposta il tempo di corsa per un cavallo esistente
                    int i = 1;
                    System.out.println("Lista cavalli:");
                    for (Cavallo c : horses) {
                        System.out.println(i++ + " " + c.getHorseName());
                    }
                    System.out.println("Inserisci il nome del cavallo:");
                    String name = scanner.nextLine();
                    System.out.println("Inserisci lo sleep:");
                    int sleepTime = scanner.nextInt();
                    scanner.nextLine();

                    boolean found = false;
                    for (Cavallo c : horses) {
                        if (c.getHorseName().equals(name)) {
                            c.setSleepTime(sleepTime);
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        System.out.println("Cavallo non trovato.");
                    }
                    break;

                case 3:
                    // Avvia la corsa
                    if (horses.isEmpty()) {
                        System.out.println("Non ci sono cavalli nella corsa!");
                        break;
                    }

                    GaraCavalli.first = null;
                    ArrayList<Cavallo> race = new ArrayList<>();
                    for (Cavallo c : horses) {
                        race.add(new Cavallo(c.getHorseName()));  // nuova istanza per ogni cavallo
                        race.get(race.size() - 1).setSleepTime(c.getSleepTime());
                    }

                    for (Cavallo c : race) {
                        c.start();
                    }
                    for (Cavallo c : race) {
                        try {
                            c.join();
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }

                    System.out.println("Il vincitore è: " + first);

                    // Dopo la corsa, chiede dove salvare il risultato
                    salvaRisultatoSuFile("Il vincitore è: " + first);
                    break;

                case 4:
                    // Azzoppa (interrompe) un cavallo scelto casualmente
                    if (!horses.isEmpty()) {
                        int rand = (int) (Math.random() * horses.size());
                        horses.get(rand).setInterrupt();
                        System.out.println(horses.get(rand).getHorseName() + " è stato azzoppato!");
                    }
                    break;

                case 5:
                    // Esce dal programma
                    x = false;
                    break;

                default:
                    System.out.println("Opzione non valida!");
                    break;
            }
        }

        scanner.close();
    }

    /**
     * Imposta il nome del cavallo vincitore.
     * Metodo sincronizzato per evitare accessi concorrenti da più thread.
     *
     * @param t nome del cavallo vincitore
     */
    public static synchronized void setFirst(String t) {
        first = t;
    }

    /**
     * Restituisce il nome del cavallo vincitore.
     * Metodo sincronizzato per garantire la consistenza dei dati.
     *
     * @return nome del cavallo vincitore
     */
    public static synchronized String getFirst() {
        return first;
    }

    /**
     * Mostra una finestra di dialogo per scegliere dove salvare il risultato della corsa
     * e scrive il testo specificato nel file selezionato.
     *
     * @param testo testo da salvare nel file
     */
    public static void salvaRisultatoSuFile(String testo) {
        try {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Scegli dove salvare il risultato");

            int returnVal = fc.showSaveDialog(null);
            if (returnVal == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                    writer.write(testo);
                    System.out.println("Risultato salvato in: " + file.getAbsolutePath());
                } catch (IOException e) {
                    System.out.println("Errore nel salvataggio: " + e.getMessage());
                }
            } else {
                System.out.println("Salvataggio annullato.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
