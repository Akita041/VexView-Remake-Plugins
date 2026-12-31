package lk.vexview.network.session;

import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.protocol.v3.ProtocolError;
import lk.vexview.core.protocol.v3.Session;

/**
 * Validates an incoming action against the player's session and current view.
 */
public final class ActionVerifier {
    private final SessionRegistry sessions;
    private final ViewRegistry views;
    private final PermissionChecker permissionChecker;

    public ActionVerifier(SessionRegistry sessions, ViewRegistry views) {
        this(sessions, views, (playerId, action) -> true);
    }

    public ActionVerifier(SessionRegistry sessions, ViewRegistry views, PermissionChecker permissionChecker) {
        this.sessions = Objects.requireNonNull(sessions, "sessions");
        this.views = Objects.requireNonNull(views, "views");
        this.permissionChecker = Objects.requireNonNull(permissionChecker, "permissionChecker");
    }

    public Decision verify(UUID playerId, Session session, GuiAction action) {
        if (playerId == null || action == null || !this.sessions.isValid(playerId, session)) {
            return Decision.reject(ProtocolError.UNAUTHORIZED);
        }
        ViewRegistry.View view = this.views.get(action.viewInstanceId());
        if (view == null) {
            return Decision.reject(ProtocolError.NOT_FOUND);
        }
        if (!view.owner().equals(playerId) || !view.isOpen()) {
            return Decision.reject(ProtocolError.UNAUTHORIZED);
        }
        if (!view.hasComponent(action.componentId())) {
            return Decision.reject(ProtocolError.NOT_FOUND);
        }
        if (!view.isEnabled(action.componentId())) {
            return Decision.reject(ProtocolError.FORBIDDEN);
        }
        if (!this.permissionChecker.allowed(playerId, action)) {
            return Decision.reject(ProtocolError.FORBIDDEN);
        }
        if (!view.isActionSeqValid(action.actionSeq())) {
            return Decision.reject(ProtocolError.INVALID_ACTION);
        }
        return Decision.allow();
    }

    public Decision verify(UUID playerId, Session session, GuiCloseAction close) {
        if (playerId == null || close == null || !this.sessions.isValid(playerId, session)) {
            return Decision.reject(ProtocolError.UNAUTHORIZED);
        }
        ViewRegistry.View view = this.views.get(close.viewInstanceId());
        if (view == null) {
            return Decision.reject(ProtocolError.NOT_FOUND);
        }
        if (!view.owner().equals(playerId) || !view.isOpen()) {
            return Decision.reject(ProtocolError.UNAUTHORIZED);
        }
        if (!view.isActionSeqValid(close.actionSeq())) {
            return Decision.reject(ProtocolError.INVALID_ACTION);
        }
        return Decision.allow();
    }

    @FunctionalInterface
    public interface PermissionChecker {
        boolean allowed(UUID playerId, GuiAction action);
    }
}
