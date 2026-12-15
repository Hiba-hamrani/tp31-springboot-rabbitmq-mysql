package oussama.microservices.messaging.domain;

import java.io.Serializable;

/**
 * Payload metier envoye dans RabbitMQ (serialise en JSON).
 *
 * Correction : l'enonce annote cette classe avec @Component. Un objet de donnees
 * recu dans le corps d'une requete n'est pas un bean Spring : l'annotation est
 * inutile et a ete retiree.
 */
public class User implements Serializable {

    private String userId;
    private String userName;

    public User() {
    }

    public User(String userId, String userName) {
        this.userId = userId;
        this.userName = userName;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Override
    public String toString() {
        return "User(userId=" + userId + ", userName=" + userName + ")";
    }
}
