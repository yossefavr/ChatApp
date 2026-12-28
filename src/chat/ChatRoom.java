package chat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;
import jakarta.websocket.Session;

public class ChatRoom {

    private final Set<Session> clients =
            new CopyOnWriteArraySet<>();

    private final Object sendLock = new Object();

    public void join(Session session) {
        clients.add(session);
    }

    public void leave(Session session) {
        clients.remove(session);
    }

    public int size() {
        return clients.size();
    }

    public void broadcast(String message) {
        List<Session> failed = new ArrayList<>();

        // All broadcasts use the same lock.
        synchronized (sendLock) {
            for (Session client : clients) {
                if (!client.isOpen()) {
                    failed.add(client);
                    continue;
                }

                try {
                    client.getBasicRemote().sendText(message);
                } catch (IOException | IllegalStateException e) {
                    failed.add(client);
                    System.err.println("Send failed: " + client.getId());
                }
            }
            clients.removeAll(failed);
        }

        // Close failed connections outside the lock.
        for (Session client : failed) {
            if (client.isOpen()) {
                try {
                    client.close();
                } catch (IOException e) {
                    System.err.println("Close failed: " + e);
                }
            }
        }
    }
}
