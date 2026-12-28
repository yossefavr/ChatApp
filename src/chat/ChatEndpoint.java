package chat;

import java.io.IOException;
import java.util.List;
import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

@ServerEndpoint("/chat")
public class ChatEndpoint {

    private static final ChatRoom ROOM = new ChatRoom();

    // Each connection normally gets its own endpoint instance.
    private String name;

    @OnOpen
    public void onOpen(Session session) throws IOException {
        List<String> names =
                session.getRequestParameterMap().get("name");

        String candidate = names == null || names.isEmpty()
                ? "" : names.get(0).strip();

        if (!candidate.matches("[\\p{L}\\p{N} _-]{1,24}")) {
            session.close(new CloseReason(
                    CloseReason.CloseCodes.VIOLATED_POLICY,
                    "Invalid display name"));
            return;
        }

        name = candidate;
        ROOM.join(session);

        System.out.println("Join " + name
                + " | connected: " + ROOM.size());
    }

    @OnMessage(maxMessageSize = 2048)
    public void onMessage(String message, Session session) {
        if (name == null || !session.isOpen()) {
            return;
        }

        String text = message.strip();
        if (text.isEmpty() || text.length() > 500) {
            return;
        }

        System.out.println("Message handled by "
                + Thread.currentThread().getName());

        ROOM.broadcast(name + ": " + text);
    }

    @OnClose
    public void onClose(Session session) {
        ROOM.leave(session);
        System.out.println("Disconnected: " + session.getId()
                + " | connected: " + ROOM.size());
    }

    @OnError
    public void onError(Session session, Throwable error) {
        ROOM.leave(session);
        System.err.println("WebSocket error: " + error);
        if (session.isOpen()) {
            try {
                session.close();
            } catch (IOException e) {
                System.err.println("Close failed: " + e);
            }
        }
    }
}
