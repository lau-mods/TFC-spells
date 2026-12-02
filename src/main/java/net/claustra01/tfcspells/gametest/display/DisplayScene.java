package net.claustra01.tfcspells.gametest.display;

import java.util.List;

import javax.annotation.Nullable;

import net.claustra01.tfcspells.structure.StructureConversionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class DisplayScene {
    public static final Vec3i SIZE = new Vec3i(12, 6, 12);

    private DisplayScene() {
    }

    public static BlockPos origin(GameTestHelper helper) {
        return helper.absolutePos(new BlockPos(1, 1, 1));
    }

    public static Placement place(GameTestHelper helper, String structurePath, long seed, Runnable build) {
        return place(helper, origin(helper), structurePath, seed, build);
    }

    public static Placement place(
            GameTestHelper helper, BlockPos origin, String structurePath, long seed, Runnable build) {
        Captured captured = capture(helper, origin, build);
        ServerLevel level = helper.getLevel();
        ResourceLocation structure = ResourceLocation.fromNamespaceAndPath("irons_spellbooks", structurePath);
        StructureConversionContext.begin(seed, structure, origin);
        try {
            captured.template().placeInWorld(
                    level, origin, origin, new StructurePlaceSettings(), RandomSource.create(seed), Block.UPDATE_ALL);
        } finally {
            StructureConversionContext.end();
        }
        return placement(level, origin, captured);
    }

    public static Placement placeThroughStructureStart(
            GameTestHelper helper, BlockPos origin, String structurePath, long seed, Runnable build) {
        Captured captured = capture(helper, origin, build);
        ServerLevel level = helper.getLevel();
        StructurePlaceSettings settings = new StructurePlaceSettings().setKnownShape(true);
        DisplayTemplatePiece piece = new DisplayTemplatePiece(
                level.getServer().getStructureManager(), captured.template(), settings, origin);
        BoundingBox box = new BoundingBox(
                origin.getX(), origin.getY(), origin.getZ(),
                origin.getX() + SIZE.getX() - 1, origin.getY() + SIZE.getY() - 1, origin.getZ() + SIZE.getZ() - 1);
        ChunkPos chunkPos = new ChunkPos(origin);
        StructureStart start = new StructureStart(
                level.registryAccess().registryOrThrow(Registries.STRUCTURE)
                        .get(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", structurePath)),
                chunkPos, 0, new PiecesContainer(List.of(piece)));
        start.placeInChunk(level, level.structureManager(), level.getChunkSource().getGenerator(),
                RandomSource.create(seed), box, chunkPos);
        return placement(level, origin, captured);
    }

    private static Captured capture(GameTestHelper helper, BlockPos origin, Runnable build) {
        ServerLevel level = helper.getLevel();
        clear(level, origin);
        discard(level, origin);
        build.run();

        ItemFrame sourceFrame = firstFrame(level, origin);
        ArmorStand sourceStand = firstStand(level, origin);
        Vec3 framePosition = sourceFrame == null ? null : sourceFrame.position();
        Direction frameDirection = sourceFrame == null ? null : sourceFrame.getDirection();
        Vec3 standPosition = sourceStand == null ? null : sourceStand.position();
        float standYaw = sourceStand == null ? 0.0F : sourceStand.getYRot();

        StructureTemplate template = new StructureTemplate();
        template.fillFromWorld(level, origin, SIZE, true, null);
        clear(level, origin);
        discard(level, origin);
        return new Captured(template, framePosition, frameDirection, standPosition, standYaw);
    }

    private static Placement placement(ServerLevel level, BlockPos origin, Captured captured) {
        return new Placement(
                firstFrame(level, origin), firstStand(level, origin),
                captured.framePosition(), captured.frameDirection(), captured.standPosition(), captured.standYaw());
    }

    private static void clear(Level level, BlockPos origin) {
        for (int x = 0; x < SIZE.getX(); x++) {
            for (int y = 0; y < SIZE.getY(); y++) {
                for (int z = 0; z < SIZE.getZ(); z++) {
                    level.setBlock(origin.offset(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_NONE);
                }
            }
        }
    }

    private static void discard(Level level, BlockPos origin) {
        for (Entity entity : level.getEntitiesOfClass(Entity.class, bounds(origin), entity -> !(entity instanceof Player))) {
            entity.discard();
        }
    }

    @Nullable
    private static ItemFrame firstFrame(Level level, BlockPos origin) {
        return level.getEntitiesOfClass(ItemFrame.class, bounds(origin)).stream()
                .filter(frame -> !frame.isRemoved())
                .findFirst()
                .orElse(null);
    }

    @Nullable
    private static ArmorStand firstStand(Level level, BlockPos origin) {
        return level.getEntitiesOfClass(ArmorStand.class, bounds(origin)).stream()
                .filter(stand -> !stand.isRemoved())
                .findFirst()
                .orElse(null);
    }

    private static AABB bounds(BlockPos origin) {
        return new AABB(
                origin.getX(), origin.getY(), origin.getZ(),
                origin.getX() + SIZE.getX(), origin.getY() + SIZE.getY(), origin.getZ() + SIZE.getZ());
    }

    public record Placement(
            @Nullable ItemFrame frame,
            @Nullable ArmorStand stand,
            @Nullable Vec3 framePosition,
            @Nullable Direction frameDirection,
            @Nullable Vec3 standPosition,
            float standYaw) {
    }

    private record Captured(
            StructureTemplate template,
            @Nullable Vec3 framePosition,
            @Nullable Direction frameDirection,
            @Nullable Vec3 standPosition,
            float standYaw) {
    }

    private static final class DisplayTemplatePiece extends TemplateStructurePiece {
        private DisplayTemplatePiece(
                StructureTemplateManager manager,
                StructureTemplate template,
                StructurePlaceSettings settings,
                BlockPos position) {
            super(StructurePieceType.JIGSAW, 0, manager,
                    ResourceLocation.fromNamespaceAndPath("tfcspells", "empty"), "", settings, position);
            this.template = template;
            this.placeSettings = settings;
            this.boundingBox = template.getBoundingBox(settings, position);
        }

        @Override
        protected void handleDataMarker(
                String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {
        }
    }
}
