package lk.vexview.gameprofile;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public class WrappedGameProfile {
    private final Object profile;
    private final UUID id;
    private final String name;
    private final WrappedPropertyMap properties;

    public WrappedGameProfile(UUID id, String name) {
        this(new LocalProfile(id, name), id, name);
    }

    public WrappedGameProfile(Object profile) {
        UUID profileId;
        String profileName;
        Objects.requireNonNull(profile, "profile");
        if (profile instanceof LocalProfile) {
            profileId = ((LocalProfile)profile).id;
        } else {
            Object idValue = WrappedGameProfile.invokeGetter(profile, "getId");
            profileId = idValue instanceof UUID ? (UUID)idValue : null;
        }
        if (profile instanceof LocalProfile) {
            profileName = ((LocalProfile)profile).name;
        } else {
            Object nameValue = WrappedGameProfile.invokeGetter(profile, "getName");
            profileName = nameValue instanceof String ? (String)nameValue : null;
        }
        this.profile = profile;
        this.id = profileId;
        this.name = profileName;
        this.properties = new WrappedPropertyMap(this);
    }

    private WrappedGameProfile(LocalProfile profile, UUID id, String name) {
        this.profile = profile;
        this.id = id;
        this.name = name;
        this.properties = new WrappedPropertyMap(this);
    }

    public WrappedPropertyMap getPropertyMap() {
        return this.properties;
    }

    public UUID getId() {
        return this.id;
    }

    public Object getProfile() {
        return this.profile;
    }

    public String getName() {
        return this.name;
    }

    final Map<String, WrappedPropertyMap.PropertyValue> localProperties() {
        Object handle = this.profile;
        if (handle instanceof LocalProfile) {
            handle = (LocalProfile)handle;
            return ((LocalProfile)handle).properties;
        }
        return null;
    }

    private static Object invokeGetter(Object target, String methodName) {
        try {
            Method method = target.getClass().getMethod(methodName, new Class[0]);
            return method.invoke(target, new Object[0]);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return null;
        }
    }

    static final class LocalProfile {
        private final UUID id;
        private final String name;
        private final Map<String, WrappedPropertyMap.PropertyValue> properties = new LinkedHashMap<String, WrappedPropertyMap.PropertyValue>();

        private LocalProfile(UUID id, String name) {
            this.id = id;
            this.name = name;
        }
    }
}
