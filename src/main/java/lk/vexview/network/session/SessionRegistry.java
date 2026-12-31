package lk.vexview.network.session;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lk.vexview.core.protocol.v3.Session;

/**
 * Maps player UUIDs to their protocol session.
 */
public final class SessionRegistry {
    private final ConcurrentMap<UUID, Session> sessions = new ConcurrentHashMap<>();

    public Session create(UUID playerId) {
        if (playerId == null) {
            throw new IllegalArgumentException("playerId must not be null");
        }
        Session session = new Session(playerId, UUID.randomUUID());
        this.sessions.put(playerId, session);
        return session;
    }

    public Session get(UUID playerId) {
        if (playerId == null) {
            return null;
        }
        return this.sessions.get(playerId);
    }

    public Session getOrCreate(UUID playerId) {
        if (playerId == null) {
            throw new IllegalArgumentException("playerId must not be null");
        }
        return this.sessions.computeIfAbsent(playerId, sessionPlayerId -> new Session(sessionPlayerId, UUID.randomUUID()));
    }

    public boolean isValid(UUID playerId, Session session) {
        return session != null && session.equals(this.get(playerId));
    }

    public void remove(UUID playerId) {
        if (playerId != null) {
            this.sessions.remove(playerId);
        }
    }

    public void clear() {
        this.sessions.clear();
    }

    public int size() {
        return this.sessions.size();
    }
}
