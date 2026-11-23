package net.azisaba.electronics.test;

import net.azisaba.electronics.Registries;
import net.azisaba.electronics.binarytag.CompoundTag;
import net.azisaba.electronics.binarytag.StringTag;
import net.azisaba.electronics.binarytag.Tag;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import xyz.acrylicstyle.util.serialization.decoder.ListValueDecoder;
import xyz.acrylicstyle.util.serialization.encoder.ListValueEncoder;

public class SerializationTest {
    @BeforeAll
    public static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Registries.bootstrap();
    }

    @Test
    public void testTagSerialization() {
        CompoundTag tag = new CompoundTag();
        tag.put("test1", StringTag.of("First Hello world!"));
        tag.put("test2", StringTag.of("Second Hello world!"));
        tag.put("test3", StringTag.of("Third Hello world!"));
        System.out.println("Encoding tag: " + tag);

        ListValueEncoder encoder = new ListValueEncoder();
        Tag.CODEC.encode(tag, encoder);

        System.out.println("Encoded tag: " + encoder.getList());

        Tag decoded = Tag.CODEC.decode(new ListValueDecoder(encoder.getList(), true));
        CompoundTag decodedCompoundTag = Assertions.assertInstanceOf(CompoundTag.class, decoded);
        Assertions.assertEquals(tag, decodedCompoundTag);
        System.out.println("Decoded tag: " + decodedCompoundTag);
    }
}
