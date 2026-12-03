package net.claustra01.tfcspells.data;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.google.common.hash.Hashing;

import net.claustra01.tfcspells.conversion.StructureBlockConverter;
import net.claustra01.tfcspells.structure.MaterialPattern;
import net.claustra01.tfcspells.structure.StructureDefinition;
import net.claustra01.tfcspells.structure.StructureDefinitions;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.state.BlockState;

public final class PatternGalleryProvider implements DataProvider {
    private static final Map<String, String> REPRESENTATIVE_TEMPLATES = Map.ofEntries(
            Map.entry("mountain_tower", "mountain_tower"),
            Map.entry("mangrove_hut", "mangrove_hut"),
            Map.entry("pyromancer_tower", "pyromancer_tower/basement"),
            Map.entry("evoker_fort", "evoker_fort/tower"),
            Map.entry("ice_spider_den", "ice_spider_den/dungeon/room_chest_snow"),
            Map.entry("impaled_icebreaker", "impaled_icebreaker"),
            Map.entry("catacombs", "catacombs/room/boiler"),
            Map.entry("ancient_battleground", "battleground/origin"),
            Map.entry("citadel", "citadel/rampart/straight"));

    private final Path structures;
    private final ResourceManager resources;

    public PatternGalleryProvider(PackOutput output, ResourceManager resources) {
        this.structures = output.getOutputFolder(PackOutput.Target.DATA_PACK).resolve("tfcspells/structure");
        this.resources = resources;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        try {
            validateTemplatePalettes();
            List<CompletableFuture<?>> writes = new ArrayList<>();
            writes.add(write(output, structures.resolve("empty.nbt"), emptyTemplate()));
            writes.add(write(output, structures.resolve("pattern_gallery.nbt"), galleryTemplate()));
            for (StructureDefinition definition : StructureDefinitions.all().values()) {
                CompoundTag source = representative(definition);
                writes.add(write(output, structures.resolve("test_piece/" + definition.id().getPath() + ".nbt"),
                        croppedTemplate(source)));
            }
            return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
        } catch (IOException exception) {
            return CompletableFuture.failedFuture(exception);
        }
    }

    @Override
    public String getName() {
        return "TFCSpells structure pattern gallery";
    }

    private void validateTemplatePalettes() throws IOException {
        Map<ResourceLocation, Resource> templates = resources.listResources(
                "structure", id -> id.getNamespace().equals("irons_spellbooks") && id.getPath().endsWith(".nbt"));
        for (StructureDefinition definition : StructureDefinitions.all().values()) {
            String prefix = templatePrefix(definition.id().getPath());
            List<CompoundTag> matching = new ArrayList<>();
            for (Map.Entry<ResourceLocation, Resource> entry : templates.entrySet()) {
                if (entry.getKey().getPath().startsWith("structure/" + prefix)) {
                    matching.add(read(entry.getValue()));
                }
            }
            if (matching.isEmpty()) {
                throw new IllegalStateException("No Iron's templates found for " + definition.id());
            }
            for (CompoundTag template : matching) {
                for (BlockState source : palette(template)) {
                    for (MaterialPattern pattern : definition.patterns()) {
                        StructureBlockConverter.convert(source, pattern);
                    }
                }
            }
        }
    }

    private CompoundTag galleryTemplate() throws IOException {
        Map<BlockState, Integer> paletteIndexes = new LinkedHashMap<>();
        ListTag palette = new ListTag();
        ListTag blocks = new ListTag();
        int index = 0;
        for (StructureDefinition definition : StructureDefinitions.all().values()) {
            CompoundTag source = representative(definition);
            for (MaterialPattern pattern : definition.patterns()) {
                addActualPiece(source, pattern, index % 4 * 14, index / 4 * 14, paletteIndexes, palette, blocks);
                index++;
            }
        }
        return templateTag(55, 8, 55, palette, blocks);
    }

    private CompoundTag representative(StructureDefinition definition) throws IOException {
        ResourceLocation sourceId = ResourceLocation.fromNamespaceAndPath(
                "irons_spellbooks", "structure/" + REPRESENTATIVE_TEMPLATES.get(definition.id().getPath()) + ".nbt");
        return read(resources.getResource(sourceId)
                .orElseThrow(() -> new IllegalStateException("Missing representative template " + sourceId)));
    }

    private static CompoundTag croppedTemplate(CompoundTag source) {
        Map<BlockState, Integer> paletteIndexes = new LinkedHashMap<>();
        ListTag palette = new ListTag();
        ListTag blocks = new ListTag();
        addActualPiece(source, null, 0, 0, paletteIndexes, palette, blocks);
        return templateTag(12, 8, 12, palette, blocks);
    }

    private static void addActualPiece(
            CompoundTag source,
            MaterialPattern pattern,
            int cellX,
            int cellZ,
            Map<BlockState, Integer> paletteIndexes,
            ListTag palette,
            ListTag blocks) {
        List<BlockState> sourcePalette = palette(source);
        ListTag sourceBlocks = source.getList("blocks", Tag.TAG_COMPOUND);
        for (int index = 0; index < sourceBlocks.size(); index++) {
            CompoundTag sourceBlock = sourceBlocks.getCompound(index);
            ListTag position = sourceBlock.getList("pos", Tag.TAG_INT);
            int x = position.getInt(0);
            int y = position.getInt(1);
            int z = position.getInt(2);
            if (x >= 12 || y >= 8 || z >= 12) {
                continue;
            }

            BlockState original = sourcePalette.get(sourceBlock.getInt("state"));
            BlockState converted = pattern == null ? original : StructureBlockConverter.convert(original, pattern);
            int stateIndex = paletteIndexes.computeIfAbsent(converted, ignored -> {
                palette.add(NbtUtils.writeBlockState(converted));
                return palette.size() - 1;
            });
            CompoundTag block = new CompoundTag();
            block.put("pos", intList(cellX + x, y, cellZ + z));
            block.putInt("state", stateIndex);
            if (sourceBlock.contains("nbt") && (pattern == null || !StructureBlockConverter.discardsBlockEntity(original))) {
                block.put("nbt", sourceBlock.getCompound("nbt").copy());
            }
            blocks.add(block);
        }
    }

    private static List<BlockState> palette(CompoundTag template) {
        ListTag palette = template.getList("palette", Tag.TAG_COMPOUND);
        List<BlockState> states = new ArrayList<>(palette.size());
        for (int index = 0; index < palette.size(); index++) {
            states.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), palette.getCompound(index)));
        }
        return states;
    }

    private static String templatePrefix(String structurePath) {
        return switch (structurePath) {
            case "ancient_battleground" -> "battleground/";
            case "mountain_tower", "mangrove_hut", "impaled_icebreaker" -> structurePath + ".nbt";
            default -> structurePath + "/";
        };
    }

    private static CompoundTag read(Resource resource) throws IOException {
        try (var input = resource.open()) {
            return NbtIo.readCompressed(input, NbtAccounter.unlimitedHeap());
        }
    }

    private static CompletableFuture<?> write(CachedOutput output, Path path, CompoundTag template) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        NbtIo.writeCompressed(template, bytes);
        byte[] data = bytes.toByteArray();
        output.writeIfNeeded(path, data, Hashing.sha1().hashBytes(data));
        return CompletableFuture.completedFuture(null);
    }

    private static CompoundTag emptyTemplate() {
        return templateTag(30, 10, 30, new ListTag(), new ListTag());
    }

    private static CompoundTag templateTag(int x, int y, int z, ListTag palette, ListTag blocks) {
        CompoundTag template = new CompoundTag();
        template.putInt("DataVersion", SharedConstants.getCurrentVersion().getDataVersion().getVersion());
        template.put("size", intList(x, y, z));
        template.put("palette", palette);
        template.put("blocks", blocks);
        template.put("entities", new ListTag());
        return template;
    }

    private static ListTag intList(int... values) {
        ListTag list = new ListTag();
        for (int value : values) {
            list.add(IntTag.valueOf(value));
        }
        return list;
    }
}
