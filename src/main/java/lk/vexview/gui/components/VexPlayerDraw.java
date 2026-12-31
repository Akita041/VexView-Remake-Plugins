package lk.vexview.gui.components;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import lk.vexview.core.protocol.v3.dto.inventory.PlayerProfile;
import lk.vexview.gameprofile.WrappedGameProfile;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class VexPlayerDraw extends VexEntityDraw {
    private String profileDataString;
    private final PlayerProfile profileData;

    public VexPlayerDraw(int x, int y, int scale, UUID playerId, String playerName) {
        super(x, y, scale, EntityType.PLAYER);
        this.profileData = VexPlayerDraw.createProfile(playerId, playerName, Map.of());
        this.profileDataString = this.profileData.toCanonicalJson();
    }

    public VexPlayerDraw(int x, int y, int scale, Object profileSource) {
        super(x, y, scale, EntityType.PLAYER);
        PlayerProfile profile;
        if (profileSource instanceof PlayerProfile playerProfile) {
            profile = playerProfile;
        } else {
            WrappedGameProfile wrapped = profileSource instanceof WrappedGameProfile existing
                    ? existing : new WrappedGameProfile(Objects.requireNonNull(profileSource, "profile"));
            LinkedHashMap<String, String> properties = new LinkedHashMap<>();
            for (String key : wrapped.getPropertyMap().keys()) {
                String value = wrapped.getPropertyMap().getProperty(key);
                if (value != null) properties.put(key, value);
            }
            profile = createProfile(Objects.requireNonNull(wrapped.getId(), "profile id"),
                    Objects.requireNonNull(wrapped.getName(), "profile name"), properties);
        }
        this.profileData = profile;
        this.profileDataString = this.profileData.toCanonicalJson();
    }

    public VexPlayerDraw(int x, int y, int scale, Player player) {
        super(x, y, scale, (Entity)player);
        Objects.requireNonNull(player, "player");
        this.profileData = VexPlayerDraw.createProfile(player.getUniqueId(), player.getName(), Map.of());
        this.profileDataString = this.profileData.toCanonicalJson();
    }

    private static PlayerProfile createProfile(UUID playerId, String playerName, Map<String, String> properties) {
        return new PlayerProfile(Objects.requireNonNull(playerId, "profile id"), Objects.requireNonNull(playerName, "profile name"), properties);
    }

    @Override
    public String getType() {
        return "playerdraw";
    }

    @Override
    public String getTypeTag() {
        return "playerdraw";
    }

    @Override
    public int getWidth() {
        return 50;
    }

    @Override
    public int getHeight() {
        return 80;
    }

    public String getData() {
        return this.profileDataString;
    }

    public PlayerProfile getProfileData() {
        return this.profileData;
    }
}
