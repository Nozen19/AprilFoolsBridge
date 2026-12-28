package dev.aprilfools.bridge.protocol.v26w14a;

import com.viaversion.viaversion.api.minecraft.data.StructuredDataKey;
import com.viaversion.viaversion.api.type.Types;

/**
 * 26w14a-only item data component keys from the ViaAprilFools 26w14a branch.
 */
public final class StructuredDataKeys26w14a {

    public static final StructuredDataKey<Boolean> FOLLOW = new StructuredDataKey<>("follow", Types.BOOLEAN);

    private StructuredDataKeys26w14a() {
    }
}
