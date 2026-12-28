package dev.aprilfools.bridge.protocol;

import com.viaversion.nbt.tag.CompoundTag;
import com.viaversion.nbt.tag.ListTag;
import com.viaversion.nbt.tag.StringTag;
import com.viaversion.viaversion.api.data.MappingDataBase;
import com.viaversion.viaversion.api.data.MappingDataLoader;
import com.viaversion.viaversion.api.data.MappingDataLoader.IdentifiersPair;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Loads mapping data bundled with this plugin. Both identifier tables and the
 * mapping file are read from the plugin jar, so the data does not depend on the
 * mapping files shipped by ViaVersion or ViaBackwards.
 */
public abstract class BundledMappingData extends MappingDataBase {

    private final String resourceDir;
    private final String unmappedVersion;
    private final String mappedVersion;
    private CompoundTag unmappedNames;
    private CompoundTag mappedNames;

    protected BundledMappingData(final String resourceDir, final String unmappedVersion, final String mappedVersion) {
        super(unmappedVersion, mappedVersion);
        this.resourceDir = resourceDir;
        this.unmappedVersion = unmappedVersion;
        this.mappedVersion = mappedVersion;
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
        return this.readBundled(name);
    }

    @Override
    protected @Nullable IdentifiersPair identifiersFromGlobalIds(final CompoundTag unmappedTag, final CompoundTag mappedTag, final String key) {
        final List<String> unmapped = this.names("names-" + this.unmappedVersion + ".nbt", key);
        final List<String> mapped = this.names("names-" + this.mappedVersion + ".nbt", key);
        if (unmapped == null || mapped == null) {
            return null;
        }
        return unmapped.equals(mapped)
            ? new IdentifiersPair(unmapped)
            : new IdentifiersPair(unmapped, mapped);
    }

    private @Nullable List<String> names(final String resource, final String key) {
        CompoundTag names;
        if (resource.equals("names-" + this.unmappedVersion + ".nbt")) {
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
        try (InputStream stream = BundledMappingData.class.getResourceAsStream("/" + this.resourceDir + name)) {
            if (stream == null) {
                throw new IllegalStateException("Missing bundled mapping resource: " + this.resourceDir + name);
            }
            return MappingDataLoader.MAPPINGS_READER.read(stream);
        } catch (final IOException exception) {
            throw new IllegalStateException("Could not read bundled mapping resource: " + this.resourceDir + name, exception);
        }
    }

    @Override
    protected Logger getLogger() {
        return com.viaversion.viaversion.api.Via.getPlatform().getLogger();
    }
}
