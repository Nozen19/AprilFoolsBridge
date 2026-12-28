package dev.aprilfools.bridge.protocol;

import com.viaversion.viabackwards.api.data.BackwardsMappingData;
import com.viaversion.viaversion.api.data.BiMappings;
import com.viaversion.viaversion.api.data.FullMappings;
import com.viaversion.viaversion.api.data.MappingData;
import com.viaversion.viaversion.api.data.MappingDataLoader;
import com.viaversion.viaversion.api.data.Mappings;
import com.viaversion.viaversion.api.data.ParticleMappings;
import com.viaversion.viaversion.api.minecraft.RegistryType;
import com.viaversion.viaversion.api.minecraft.TagData;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.Nullable;

/**
 * Presents the ViaAprilFools 20w14infinite -> 1.16 mappings in the opposite
 * direction (1.16 server -> 20w14infinite client) so ViaVersion rewriters can
 * be reused for the reverse protocol.
 */
public final class Inverted20w14MappingData implements MappingData {

    private final BackwardsMappingData delegate;
    private ParticleMappings invertedParticleMappings;

    public Inverted20w14MappingData(final BackwardsMappingData delegate) {
        this.delegate = delegate;
    }

    public BackwardsMappingData delegate() {
        return this.delegate;
    }

    @Override
    public void load() {
        // ViaAprilFools loads and owns the original mapping data.
    }

    @Override
    public int getNewBlockStateId(final int id) {
        final Mappings mappings = this.inverse(this.delegate.getBlockStateMappings());
        return mappings == null ? id : mappings.getNewId(id);
    }

    @Override
    public int getNewBlockId(final int id) {
        final Mappings mappings = this.inverse(this.delegate.getBlockMappings());
        return mappings == null ? id : mappings.getNewId(id);
    }

    @Override
    public int getOldBlockId(final int id) {
        return this.delegate.getNewBlockId(id);
    }

    @Override
    public int getNewItemId(final int id) {
        return this.delegate.getOldItemId(id);
    }

    @Override
    public int getOldItemId(final int id) {
        return this.delegate.getNewItemId(id);
    }

    @Override
    public int getNewParticleId(final int id) {
        final ParticleMappings mappings = this.getParticleMappings();
        if (mappings == null) {
            return id;
        }
        final int mapped = mappings.getNewId(id);
        return mapped == -1 ? id : mapped;
    }

    @Override
    public int getNewAttributeId(final int id) {
        final Mappings mappings = this.inverse(this.delegate.getAttributeMappings());
        return mappings == null ? id : mappings.getNewId(id);
    }

    @Override
    public int getNewSoundId(final int id) {
        return this.delegate.getOldSoundId(id);
    }

    @Override
    public int getOldSoundId(final int id) {
        return this.delegate.getNewSoundId(id);
    }

    @Override
    public @Nullable List<TagData> getTags(final RegistryType type) {
        return null;
    }

    @Override
    public @Nullable BiMappings getItemMappings() {
        return this.inverse(this.delegate.getItemMappings());
    }

    @Override
    public @Nullable FullMappings getFullItemMappings() {
        return this.inverse(this.delegate.getFullItemMappings());
    }

    @Override
    public @Nullable ParticleMappings getParticleMappings() {
        if (this.invertedParticleMappings == null) {
            final ParticleMappings source = this.delegate.getParticleMappings();
            if (source == null) {
                return null;
            }
            final FullMappings inverse = source.inverse();
            final List<String> unmapped = new ArrayList<>(inverse.size());
            for (int i = 0; i < inverse.size(); i++) {
                unmapped.add(inverse.identifier(i));
            }
            final List<String> mapped = new ArrayList<>(inverse.mappedSize());
            for (int i = 0; i < inverse.mappedSize(); i++) {
                mapped.add(inverse.mappedIdentifier(i));
            }
            this.invertedParticleMappings = new ParticleMappings(
                new MappingDataLoader.IdentifiersPair(unmapped, mapped, false),
                inverse
            );
        }
        return this.invertedParticleMappings;
    }

    @Override
    public @Nullable Mappings getBlockMappings() {
        return this.inverse(this.delegate.getBlockMappings());
    }

    @Override
    public @Nullable FullMappings getFullBlockMappings() {
        return this.inverse(this.delegate.getFullBlockMappings());
    }

    @Override
    public @Nullable Mappings getBlockStateMappings() {
        return this.inverse(this.delegate.getBlockStateMappings());
    }

    @Override
    public @Nullable Mappings getSoundMappings() {
        return this.inverse(this.delegate.getSoundMappings());
    }

    @Override
    public @Nullable FullMappings getFullSoundMappings() {
        return this.inverse(this.delegate.getFullSoundMappings());
    }

    @Override
    public @Nullable Mappings getStatisticsMappings() {
        return this.inverse(this.delegate.getStatisticsMappings());
    }

    @Override
    public @Nullable Mappings getMenuMappings() {
        return this.inverse(this.delegate.getMenuMappings());
    }

    @Override
    public @Nullable Mappings getEnchantmentMappings() {
        return this.inverse(this.delegate.getEnchantmentMappings());
    }

    @Override
    public @Nullable Mappings getPaintingMappings() {
        return this.inverse(this.delegate.getPaintingMappings());
    }

    @Override
    public @Nullable Mappings getFluidMappings() {
        return this.inverse(this.delegate.getFluidMappings());
    }

    @Override
    public @Nullable Mappings getMobEffectMappings() {
        return this.inverse(this.delegate.getMobEffectMappings());
    }

    @Override
    public @Nullable Mappings getPotionMappings() {
        return this.inverse(this.delegate.getPotionMappings());
    }

    @Override
    public @Nullable FullMappings getBlockEntityMappings() {
        return this.inverse(this.delegate.getBlockEntityMappings());
    }

    @Override
    public @Nullable FullMappings getAttributeMappings() {
        return this.inverse(this.delegate.getAttributeMappings());
    }

    @Override
    public @Nullable FullMappings getEntityMappings() {
        return this.inverse(this.delegate.getEntityMappings());
    }

    @Override
    public @Nullable FullMappings getArgumentTypeMappings() {
        return this.inverse(this.delegate.getArgumentTypeMappings());
    }

    @Override
    public @Nullable FullMappings getRecipeSerializerMappings() {
        return this.inverse(this.delegate.getRecipeSerializerMappings());
    }

    @Override
    public @Nullable FullMappings getSlotDisplayMappings() {
        return this.inverse(this.delegate.getSlotDisplayMappings());
    }

    @Override
    public @Nullable FullMappings getDataComponentSerializerMappings() {
        return this.inverse(this.delegate.getDataComponentSerializerMappings());
    }

    @Override
    public @Nullable FullMappings getFullMappings(final MappingType mappingType) {
        return switch (mappingType) {
            case ITEM -> this.getFullItemMappings();
            case BLOCK -> this.getFullBlockMappings();
            case SOUND -> this.getFullSoundMappings();
            case ENTITY_TYPE -> this.getEntityMappings();
        };
    }

    @Override
    public com.viaversion.viaversion.libs.fastutil.ints.IntSet changedBlocks() {
        return null;
    }

    @Override
    public @Nullable Set<String> changedEnvironmentAttributes() {
        return null;
    }

    private @Nullable Mappings inverse(final @Nullable Mappings mappings) {
        return mappings == null ? null : mappings.inverse();
    }

    private @Nullable BiMappings inverse(final @Nullable BiMappings mappings) {
        return mappings == null ? null : mappings.inverse();
    }

    private @Nullable FullMappings inverse(final @Nullable FullMappings mappings) {
        return mappings == null ? null : mappings.inverse();
    }
}
