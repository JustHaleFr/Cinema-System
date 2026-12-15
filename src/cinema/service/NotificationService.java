package cinema.service;

import cinema.exceptions.BusinessException;
import cinema.model.Notification;
import cinema.repository.DataStore;

import java.io.IOException;
import java.util.ArrayList;

public class NotificationService {
    private DataStore ds;

    public NotificationService(DataStore ds) {
        this.ds = ds;
    }

    public void send(String username, String msg) throws BusinessException, IOException {
        if (ds.getUser(username) == null) {
            throw new BusinessException("User not found");
        }
        if (msg.isEmpty()) {
            throw new BusinessException("The message is empty");
        }
        ds.addNotification(new Notification(username, msg));
        ds.save();
    }

    public ArrayList<Notification> getMessages(String username) {
        return ds.getNotifications(username);
    }
}
