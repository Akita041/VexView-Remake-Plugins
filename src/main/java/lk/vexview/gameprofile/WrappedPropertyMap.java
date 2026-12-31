package lk.vexview.gameprofile;

import com.google.common.collect.ForwardingMultimap;
import com.google.common.collect.Multimap;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class WrappedPropertyMap {
    private final WrappedGameProfile profile;
    private final Map<String, PropertyValue> properties;

    public WrappedPropertyMap(ForwardingMultimap<String, ?> forwardingMultimap) {
        this.profile = null;
        this.properties = new LinkedHashMap<String, PropertyValue>();
        WrappedPropertyMap.copyProperties(forwardingMultimap, this.properties);
    }

    WrappedPropertyMap(WrappedGameProfile wrappedGameProfile) {
        this.profile = wrappedGameProfile;
        Map<String, PropertyValue> localProperties = wrappedGameProfile.localProperties();
        if (localProperties != null) {
            this.properties = localProperties;
            return;
        }
        this.properties = new LinkedHashMap<String, PropertyValue>();
        WrappedPropertyMap.copyProperties(WrappedPropertyMap.invokeGetter(wrappedGameProfile.getProfile(), "getProperties"), this.properties);
    }

    public String getProperty(String key) {
        PropertyValue property = this.properties.get(key);
        if (property == null) {
            return null;
        }
        return property.value;
    }

    public String getSignature(String key) {
        PropertyValue property = this.properties.get(key);
        if (property == null) {
            return null;
        }
        return property.signature;
    }

    public WrappedPropertyMap put(String key, String value, String signature) {
        this.properties.put(key, new PropertyValue(value, signature));
        return this;
    }

    public WrappedGameProfile getProfile() {
        return this.profile;
    }

    public Set<String> keys() {
        return Collections.unmodifiableSet(this.properties.keySet());
    }

    private static void copyProperties(Object source, Map<String, PropertyValue> properties) {
        if (!(source instanceof Multimap)) {
            return;
        }
        Multimap<?, ?> multimap = (Multimap<?, ?>)source;
        for (Map.Entry<?, ?> entry : multimap.entries()) {
            Object key = entry.getKey();
            if (!(key instanceof String)) continue;
            String name = (String)key;
            if (properties.containsKey(name)) continue;
            PropertyValue property = WrappedPropertyMap.readProperty(entry.getValue());
            if (property == null) continue;
            properties.put(name, property);
        }
    }

    private static PropertyValue readProperty(Object property) {
        Object rawValue = WrappedPropertyMap.invokeGetter(property, "value");
        if (!(rawValue instanceof String)) {
            rawValue = WrappedPropertyMap.invokeGetter(property, "getValue");
        }
        if (!(rawValue instanceof String)) {
            return null;
        }
        String value = (String)rawValue;
        Object rawSignature = WrappedPropertyMap.invokeGetter(property, "signature");
        if (!(rawSignature instanceof String)) {
            rawSignature = WrappedPropertyMap.invokeGetter(property, "getSignature");
        }
        return new PropertyValue(value, rawSignature instanceof String ? (String)rawSignature : null);
    }

    private static Object invokeGetter(Object target, String methodName) {
        if (target == null) {
            return null;
        }
        try {
            Method method = target.getClass().getMethod(methodName, new Class[0]);
            return method.invoke(target, new Object[0]);
        }
        catch (ReflectiveOperationException reflectiveOperationException) {
            return null;
        }
    }

    static final class PropertyValue {
        private final String value;
        private final String signature;

        private PropertyValue(String value, String signature) {
            this.value = value;
            this.signature = signature;
        }
    }
}
