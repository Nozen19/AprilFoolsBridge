package dev.aprilfools.bridge.protocol.v26w14a;

import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.nbt.tag.ListTag;
import com.viaversion.nbt.tag.StringTag;
import com.viaversion.viaaprilfools.api.data.VAFMappingData;
import com.viaversion.viaversion.api.data.MappingDataLoader;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Loads the ViaAprilFools 26w14a mapping data that the plugin bundles for its
 * 26w14a client bridge. The 26.1 identifiers come from the installed
 * ViaVersion, while the 26w14a identifiers and mappings come from the plugin.
 */
public final class MappingData26w14a extends VAFMappingData {

    private static final String RESOURCE_DIR = "/assets/aprilfoolsbridge/v26w14a/";
    private CompoundTag unmappedNames;
    private CompoundTag mappedNames;

    public MappingData26w14a() {
        super("26.1", "26w14a");
    }

    @Override
    protected MappingDataLoader.IdentifiersPair identifiersFromGlobalIds(final CompoundTag unmappedTag, final CompoundTag mappedTag, final String key) {
        // ViaVersion changed its global identifier table after the 26w14a branch
        // was written, so the stored 26w14a global IDs do not resolve to the same
        // names. Use pre-decoded name lists instead of the global table.
        final List<String> unmapped = this.names("names-26.1.nbt", key);
        final List<String> mapped = this.names("names-26w14a.nbt", key);
        if (unmapped == null || mapped == null) {
            return null;
        }
        return unmapped.equals(mapped)
            ? new MappingDataLoader.IdentifiersPair(unmapped)
            : new MappingDataLoader.IdentifiersPair(unmapped, mapped);
    }

    @Override
    protected @Nullable CompoundTag readMappingsFile(final String name) {
        return this.readBundled(name);
    }

    @Override
    protected @Nullable CompoundTag readMappedIdentifiersFile(final String name) {
        return this.readBundled(name);
    }

    @Override
    protected @Nullable CompoundTag readUnmappedIdentifiersFile(final String name) {
        // 26.1 identifiers are shipped with ViaVersion and must match the
        // installed ViaVersion version.
        return MappingDataLoader.INSTANCE.loadNBT(name, true);
    }

    private @Nullable List<String> names(final String resource, final String key) {
        CompoundTag names;
        if (resource.startsWith("names-26.1")) {
            if (this.unmappedNames == null) {
                this.unmappedNames = this.readBundled(resource);
            }
            names = this.unmappedNames;
        } else {
            if (this.mappedNames == null) {
                this.mappedNames = this.readBundled(resource);
            }
            names = this.mappedNames;
        }
        final ListTag<StringTag> list = names.getListTag(key, StringTag.class);
        if (list == null) {
            return null;
        }
        final List<String> result = new ArrayList<>(list.size());
        for (final StringTag value : list) {
            result.add(value.getValue());
        }
        return result;
    }

    private CompoundTag readBundled(final String name) {
        try (InputStream stream = MappingData26w14a.class.getResourceAsStream(RESOURCE_DIR + name)) {
            if (stream == null) {
                throw new IllegalStateException("Missing bundled 26w14a mapping resource: " + name);
            }
            return MappingDataLoader.MAPPINGS_READER.read(stream);
        } catch (final IOException exception) {
            throw new IllegalStateException("Could not read bundled 26w14a mapping resource: " + name, exception);
        }
    }
}
