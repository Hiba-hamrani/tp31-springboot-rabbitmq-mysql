package com.oussama.rabbitmicro;

import java.util.Date;

/**
 * Message echange au format JSON entre le Producer et le Consumer.
 * messageId et messageDate sont completes cote serveur.
 * (Getters/setters ecrits a la main a la place de Lombok.)
 */
public class CustomMessage {

    private String messageId;
    private String message;
    private Date messageDate;

    public CustomMessage() {
    }

    public CustomMessage(String messageId, String message, Date messageDate) {
        this.messageId = messageId;
        this.message = message;
        this.messageDate = messageDate;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getMessageDate() {
        return messageDate;
    }

    public void setMessageDate(Date messageDate) {
        this.messageDate = messageDate;
    }

    @Override
    public String toString() {
        return "CustomMessage(messageId=" + messageId
                + ", message=" + message
                + ", messageDate=" + messageDate + ")";
    }
}
