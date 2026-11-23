package net.azisaba.electronics.util;

import org.jetbrains.annotations.NotNull;
import xyz.acrylicstyle.util.serialization.codec.Codec;

public interface CodecSerializable<T> {
    @NotNull
    Codec<? extends T> codec();
}
