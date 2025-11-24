import java.util.ArrayList;

class Producteur extends Thread
{
    static final int MAXFILE = 5;
    static final int MAXMESSAGES = 50;
    private ArrayList<String> messages;
    private int nbMessage;

    public Producteur() {
        messages = new ArrayList<String>();
        nbMessage = 0;
    }
    public void run(){
        try {
            while (nbMessage < MAXMESSAGES) {
                insererMessage();
                System.out.println("Message numero "+nbMessage+" produit");
                nbMessage++;
                sleep(1000);
            }
        }
        catch (InterruptedException e) {}
    }
    private void insererMessage () {
        synchronized (messages) {
            while (messages.size() == MAXFILE) {
                System.out.println("File pleine");
                try {
                    messages.wait();
                } catch (InterruptedException e) {
                }
            }

            messages.add(new java.util.Date().toString());
            messages.notify();
        }
    }
    public String recupererMessage() {
        synchronized (messages) {
            while (messages.size() == 0) {
                System.out.println("File vide");
                try {
                    messages.wait();
                } catch (InterruptedException e) {
                }
            }
            String message = (String) messages.get(0);
            messages.remove(0);
            messages.notify();
            return message;
        }
    }
}

class Consommateur extends Thread
{
    static final int MAXMESSAGES = 50;
    private int nbMessage;

    Producteur producteur;
    Consommateur(Producteur p) {
        producteur = p ;
        nbMessage++;
    }

    public void run(){
        try {
            while (nbMessage < MAXMESSAGES) {
                String message = producteur.recupererMessage();
                System.out.println("Message numero "+nbMessage+" recu : " +message);
                nbMessage++;
                sleep(500);
            }
        }
        catch (InterruptedException e) {}
    }
}

public class Distributeur {
    public static void main(String [] args) {
        Producteur p = new Producteur();
        p.start();
        Consommateur c = new Consommateur(p);
        c.start();
    }
}
