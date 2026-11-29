package domain;


public class Trainer extends Person {


    private int maxClients;


    public Trainer(String id, String documentId, String firstName, String lastName, String email,
            int maxClients) {
        super(id, documentId, firstName, lastName, email);
        setMaxClients(maxClients, 0);
    }


    public int getMaxClients() {
        return maxClients;
    }

    public void setMaxClients(int max, int currentClients) {
        if (max < 1 || max > 30) {
            throw new IllegalArgumentException("The maximum of clients must be between 1 and 30.");
        }
        if (max < currentClients) {
            throw new IllegalArgumentException("The trainer already has " + currentClients + " clients.");
        }
        this.maxClients = max;
    }

    public boolean canAcceptClient(int currentClients) {
        return isActive() && currentClients < maxClients;
    }

    @Override
    public String getRole() {
        return "Trainer";
    }

}
