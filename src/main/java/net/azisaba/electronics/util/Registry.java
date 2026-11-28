package net.azisaba.electronics.util;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NonNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;
import xyz.acrylicstyle.util.serialization.decoder.ValueDecoder;
import xyz.acrylicstyle.util.serialization.encoder.ValueEncoder;

import java.util.*;

public class Registry<T> {
    protected final Class<T> baseClass;
    private Map<String, T> map = new HashMap<>();

    /**
     * Create a new registry without a base class. {@link #register(Named)} will be disabled.
     */
    public Registry() {
        this(null);
    }

    /**
     * Create a new registry with the base class for usage with {@link #register(Named)}.
     * @param baseClass The base class of {@link T}.
     */
    public Registry(@Nullable Class<T> baseClass) {
        this.baseClass = baseClass;
    }

    /**
     * Provides the unmodifiable copy of the internal map.
     * @return The registry map (immutable!)
     */
    @Contract(pure = true)
    protected final @NotNull @Unmodifiable Map<String, T> getMap() {
        return Map.copyOf(map);
    }

    /**
     * Freezes the registry, making it immutable.
     */
    public final void freeze() {
        map = Map.copyOf(map);
    }

    /**
     * Attempts to register the given value.
     * @param value The value to register. Must extend {@link Named} *and* {@link T}.
     * @return The registered value
     * @param <N> Type of value
     * @throws ClassCastException If the value does not extend {@link T}.
     * @throws IllegalStateException If the registry does not have a base class defined (in constructor).
     * @throws NullPointerException If the value is null.
     */
    @SuppressWarnings("unchecked")
    public <N extends Named> N register(@NotNull N value) {
        if (baseClass == null) throw new IllegalStateException("Cannot register value without base class. Use Registry#register(String, T) instead");
        return (N) register(value.getName(), baseClass.cast(value));
    }

    /**
     * Attempts to register the given value.
     * @param key The key to register the value under.
     * @param value The value to register.
     * @return The registered value.
     * @throws NullPointerException If the key or value is null.
     */
    public @NotNull T register(@NotNull String key, @NotNull T value) {
        map.put(key, Objects.requireNonNull(value, "Cannot register null value"));
        return value;
    }

    public @Nullable T get(@Nullable String key) {
        return map.get(key);
    }

    /**
     * Get the value registered under the given key, or throws {@link NoSuchElementException} if the value is not found.
     * @param key The key
     * @return The value
     * @throws NoSuchElementException If the element is not found
     */
    public @NotNull T getOrThrow(@Nullable String key) {
        T value = map.get(key);
        if (value == null) {
            throw new NoSuchElementException("Missing registration: " + key);
        }
        return value;
    }

    public boolean containsKey(@Nullable String key) {
        return map.containsKey(key);
    }

    public @NotNull Set<String> keySet() {
        return map.keySet();
    }

    public @NotNull Collection<T> values() {
        return map.values();
    }

    public @Nullable String getKey(@Nullable T value) {
        for (Map.Entry<String, T> entry : map.entrySet()) {
            if (entry.getValue().equals(value)) {
                return entry.getKey();
            }
        }
        return null;
    }

    public @NotNull String getKeyOrThrow(@Nullable T value) {
        String key = getKey(value);
        if (key == null) {
            throw new NoSuchElementException("Missing registration: " + value);
        }
        return key;
    }

    public @NotNull Codec<T> byNameCodec() {
        return Codec.of((t, e) -> e.encodeString(getKeyOrThrow(t)), (d) -> getOrThrow(d.decodeString()), "Registry<" + baseClass + ">");
    }
}
