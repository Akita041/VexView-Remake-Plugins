package lk.vexview.builders;

import java.util.Objects;
import java.util.UUID;
import lk.vexview.gameprofile.WrappedGameProfile;
import lk.vexview.gui.components.VexEntityDraw;
import lk.vexview.gui.components.VexPlayerDraw;
import lk.vexview.hud.VexEntityDrawShow;
import lk.vexview.hud.VexPlayerDrawShow;
import lk.vexview.hud.VexShow;
import lk.vexview.tag.TagDirection;
import lk.vexview.tag.components.VexEntityDrawTag;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

public class EntityDrawBuilder<T extends Entity> extends Locator {
    public int scale = 1;

    protected EntityDrawBuilder() {
    }

    public static <T extends Entity> EntityDrawBuilder<T> builder() {
        return new EntityDrawBuilder<T>();
    }

    @Override
    public EntityDrawBuilder<T> location(int x, int y) {
        super.location(x, y);
        return this;
    }

    @Override
    public EntityDrawBuilder<T> offset(int offsetX, int offsetY) {
        super.offset(offsetX, offsetY);
        return this;
    }

    public EntityDrawBuilder<T> scale(int scale) {
        this.scale = scale;
        return this;
    }

    public <V extends Entity> EntityDrawBuilder<V> of(V entity) {
        if (entity instanceof Player) {
            return this.player().of(entity);
        }
        EntityEntityDrawBuilder<V> entityBuilder = new EntityEntityDrawBuilder<>();
        this.copyEntityStateTo(entityBuilder, null);
        return entityBuilder.of(entity);
    }

    public EntityDrawBuilder<T> of(EntityType entityType) {
        EntityTypeDrawBuilder<T> typeBuilder = new EntityTypeDrawBuilder<>();
        this.copyEntityStateTo(typeBuilder, null);
        return typeBuilder.of(entityType);
    }

    public PlayerDrawBuilder player() {
        PlayerDrawBuilder playerDrawBuilder = new PlayerDrawBuilder();
        this.copyEntityStateTo(playerDrawBuilder, null);
        return playerDrawBuilder;
    }

    public PlayerDrawBuilder player(String playerName, UUID playerId) {
        PlayerDrawBuilder.PlayerNUDrawBuilder nameAndIdBuilder = new PlayerDrawBuilder.PlayerNUDrawBuilder();
        this.copyEntityStateTo(nameAndIdBuilder, null);
        return nameAndIdBuilder.player(playerName, playerId);
    }

    public PlayerDrawBuilder player(WrappedGameProfile wrappedGameProfile) {
        PlayerDrawBuilder.PlayerProfileBuilder playerProfileBuilder = new PlayerDrawBuilder.PlayerProfileBuilder();
        this.copyEntityStateTo(playerProfileBuilder, null);
        return playerProfileBuilder.player(wrappedGameProfile);
    }

    public VexEntityDraw build() {
        throw new UnsupportedOperationException("请先调用 of 或 player 指定实体");
    }

    public VexShow buildHUD(String id, int time, int z, boolean rotate) {
        return new VexEntityDrawShow(id, this.build(), time, rotate, z);
    }

    public VexEntityDrawTag buildTag(String id, double x, double y, double z, TagDirection tagDirection) {
        return new VexEntityDrawTag(x, y, z, tagDirection, id, this.build());
    }

    @Override
    public EntityDrawBuilder<T> copy(Locator locator) {
        EntityDrawBuilder<T> entityDrawBuilder = new EntityDrawBuilder<T>();
        this.copyEntityStateTo(entityDrawBuilder, locator);
        return entityDrawBuilder;
    }

    protected final void copyEntityStateTo(EntityDrawBuilder<?> entityDrawBuilder, Locator locator) {
        this.copyLocationTo(entityDrawBuilder, locator);
        entityDrawBuilder.scale = this.scale;
    }

    public static class PlayerDrawBuilder extends EntityDrawBuilder<Player> {
        @Override
        public PlayerDrawBuilder player() {
            return this;
        }

        @Override
        public VexPlayerDraw build() {
            throw new UnsupportedOperationException("请先调用 of 或 player 指定玩家");
        }

        @Override
        public <V extends Entity> EntityDrawBuilder<V> of(V entity) {
            PlayerEntityDrawBuilder playerEntityDrawBuilder = new PlayerEntityDrawBuilder();
            this.copyEntityStateTo(playerEntityDrawBuilder, null);
            return playerEntityDrawBuilder.of(entity);
        }

        @Override
        public EntityDrawBuilder<Player> of(EntityType entityType) {
            if (entityType != EntityType.PLAYER) {
                throw new UnsupportedOperationException("玩家模型只支持 EntityType.PLAYER");
            }
            return this;
        }

        @Override
        public VexShow buildHUD(String id, int time, int z, boolean rotate) {
            return new VexPlayerDrawShow(id, this.build(), time, rotate, z);
        }

        @Override
        public VexEntityDrawTag buildTag(String id, double x, double y, double z, TagDirection tagDirection) {
            throw new UnsupportedOperationException("玩家模型不支持 Tag");
        }

        @Override
        public PlayerDrawBuilder copy(Locator locator) {
            PlayerDrawBuilder playerDrawBuilder = new PlayerDrawBuilder();
            this.copyEntityStateTo(playerDrawBuilder, locator);
            return playerDrawBuilder;
        }

        public static class PlayerEntityDrawBuilder extends PlayerDrawBuilder {
            private Player player;

            @Override
            public VexPlayerDraw build() {
                return new VexPlayerDraw(this.xOffset, this.yOffset, this.scale, Objects.requireNonNull(this.player, "player"));
            }

            @Override
            public PlayerDrawBuilder player(String playerName, UUID playerId) {
                if (playerId == null) {
                    return this;
                }
                if (this.player == null || !playerId.equals(this.player.getUniqueId())) {
                    this.player = Bukkit.getPlayer((UUID)playerId);
                }
                if (this.player == null) {
                    throw new IllegalStateException("玩家不存在: " + String.valueOf(playerId));
                }
                return this;
            }

            @Override
            public PlayerDrawBuilder player(WrappedGameProfile wrappedGameProfile) {
                return this.player(null, Objects.requireNonNull(wrappedGameProfile, "profile").getId());
            }

            @Override
            public <V extends Entity> EntityDrawBuilder<V> of(V entity) {
                if (!(entity instanceof Player)) {
                    throw new IllegalArgumentException("仅支持 Player 实例");
                }
                this.player = (Player)entity;
                return (EntityDrawBuilder<V>)this;
            }

            @Override
            public PlayerEntityDrawBuilder copy(Locator locator) {
                PlayerEntityDrawBuilder playerEntityDrawBuilder = new PlayerEntityDrawBuilder();
                this.copyEntityStateTo(playerEntityDrawBuilder, locator);
                playerEntityDrawBuilder.player = this.player;
                return playerEntityDrawBuilder;
            }
        }

        public static class PlayerProfileBuilder extends PlayerDrawBuilder {
            private WrappedGameProfile profile;

            @Override
            public PlayerDrawBuilder player(String playerName, UUID playerId) {
                return this.player(new WrappedGameProfile(playerId, playerName));
            }

            @Override
            public PlayerDrawBuilder player(WrappedGameProfile wrappedGameProfile) {
                this.profile = Objects.requireNonNull(wrappedGameProfile, "profile");
                return this;
            }

            @Override
            public VexPlayerDraw build() {
                return new VexPlayerDraw(this.xOffset, this.yOffset, this.scale, Objects.requireNonNull(this.profile, "profile").getProfile());
            }

            @Override
            public PlayerProfileBuilder copy(Locator locator) {
                PlayerProfileBuilder playerProfileBuilder = new PlayerProfileBuilder();
                this.copyEntityStateTo(playerProfileBuilder, locator);
                playerProfileBuilder.profile = this.profile;
                return playerProfileBuilder;
            }
        }

        public static class PlayerNUDrawBuilder extends PlayerDrawBuilder {
            private UUID playerId;
            private String playerName;

            @Override
            public PlayerDrawBuilder player(WrappedGameProfile wrappedGameProfile) {
                Objects.requireNonNull(wrappedGameProfile, "profile");
                this.playerName = wrappedGameProfile.getName();
                this.playerId = wrappedGameProfile.getId();
                return this;
            }

            @Override
            public PlayerDrawBuilder player(String playerName, UUID playerId) {
                this.playerName = playerName;
                this.playerId = playerId;
                return this;
            }

            @Override
            public VexPlayerDraw build() {
                return new VexPlayerDraw(this.xOffset, this.yOffset, this.scale, this.playerId, this.playerName);
            }

            @Override
            public PlayerNUDrawBuilder copy(Locator locator) {
                PlayerNUDrawBuilder nameAndIdBuilder = new PlayerNUDrawBuilder();
                this.copyEntityStateTo(nameAndIdBuilder, locator);
                nameAndIdBuilder.playerName = this.playerName;
                nameAndIdBuilder.playerId = this.playerId;
                return nameAndIdBuilder;
            }
        }
    }

    public static class EntityEntityDrawBuilder<T extends Entity> extends EntityDrawBuilder<T> {
        private T entity;

        @Override
        public PlayerDrawBuilder player() {
            throw new UnsupportedOperationException("实体实例绘制器不能转换为玩家绘制器");
        }

        @Override
        public PlayerDrawBuilder player(String playerName, UUID playerId) {
            return super.player(playerName, playerId);
        }

        @Override
        public <V extends Entity> EntityDrawBuilder<V> of(V entity) {
            this.entity = (T)entity;
            return (EntityDrawBuilder<V>)this;
        }

        @Override
        public EntityDrawBuilder<T> of(EntityType entityType) {
            throw new UnsupportedOperationException("实体实例绘制器不支持 EntityType");
        }

        @Override
        public VexEntityDraw build() {
            return new VexEntityDraw(this.xOffset, this.yOffset, this.scale, (Entity)this.entity);
        }

        @Override
        public EntityEntityDrawBuilder<T> copy(Locator locator) {
            EntityEntityDrawBuilder<T> entityBuilder = new EntityEntityDrawBuilder<T>();
            this.copyEntityStateTo(entityBuilder, locator);
            entityBuilder.entity = this.entity;
            return entityBuilder;
        }
    }

    public static class EntityTypeDrawBuilder<T extends Entity> extends EntityDrawBuilder<T> {
        private EntityType entityType;

        @Override
        public <V extends Entity> EntityDrawBuilder<V> of(V entity) {
            throw new UnsupportedOperationException("实体类型绘制器不支持实体实例");
        }

        @Override
        public PlayerDrawBuilder player(String playerName, UUID playerId) {
            throw new UnsupportedOperationException("实体类型绘制器不能转换为玩家绘制器");
        }

        @Override
        public PlayerDrawBuilder player() {
            throw new UnsupportedOperationException("实体类型绘制器不能转换为玩家绘制器");
        }

        @Override
        public VexEntityDraw build() {
            return new VexEntityDraw(this.xOffset, this.yOffset, this.scale, Objects.requireNonNull(this.entityType, "type"));
        }

        @Override
        public EntityDrawBuilder<T> of(EntityType entityType) {
            this.entityType = entityType;
            return this;
        }

        @Override
        public EntityTypeDrawBuilder<T> copy(Locator locator) {
            EntityTypeDrawBuilder<T> typeBuilder = new EntityTypeDrawBuilder<T>();
            this.copyEntityStateTo(typeBuilder, locator);
            typeBuilder.entityType = this.entityType;
            return typeBuilder;
        }
    }
}
