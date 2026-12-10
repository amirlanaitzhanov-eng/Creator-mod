package com.creatorhorror.command;

import com.creatorhorror.CreatorHorror;
import com.creatorhorror.entity.CreatorEntity;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.entity.SpawnReason;
import net.minecraft.sound.SoundCategory;

public final class CreatorCommands {
    private CreatorCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(CommandManager.literal("creator")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("spawn")
                    .executes(ctx -> spawn(ctx.getSource(), ctx.getSource().getPosition().x,
                            ctx.getSource().getPosition().y, ctx.getSource().getPosition().z))
                    .then(CommandManager.argument("x", DoubleArgumentType.doubleArg())
                        .then(CommandManager.argument("y", DoubleArgumentType.doubleArg())
                            .then(CommandManager.argument("z", DoubleArgumentType.doubleArg())
                                .executes(ctx -> spawn(ctx.getSource(),
                                        DoubleArgumentType.getDouble(ctx, "x"),
                                        DoubleArgumentType.getDouble(ctx, "y"),
                                        DoubleArgumentType.getDouble(ctx, "z")))))))
                .then(CommandManager.literal("stage")
                    .then(CommandManager.argument("targets", EntityArgumentType.entities())
                        .then(CommandManager.argument("stage", IntegerArgumentType.integer(1, 2))
                            .executes(ctx -> {
                                int stage = IntegerArgumentType.getInteger(ctx, "stage");
                                int changed = 0;
                                for (var entity : EntityArgumentType.getEntities(ctx, "targets")) {
                                    if (entity instanceof CreatorEntity creator) {
                                        creator.setStage(stage);
                                        changed++;
                                    }
                                }
                                final int count = changed;
                                ctx.getSource().sendFeedback(() -> Text.literal("Creator: stage " + stage + " set for " + count + " monster(s)."), true);
                                return changed;
                            }))))
                .then(CommandManager.literal("jumpscare")
                    .then(CommandManager.argument("targets", EntityArgumentType.entities())
                        .executes(ctx -> {
                            int changed = 0;
                            for (var entity : EntityArgumentType.getEntities(ctx, "targets")) {
                                if (entity instanceof CreatorEntity creator) { creator.triggerJumpscare(); changed++; }
                            }
                            final int count = changed;
                            ctx.getSource().sendFeedback(() -> Text.literal("Creator jumpscare triggered for " + count + " monster(s)."), true);
                            return changed;
                        })))
                .then(CommandManager.literal("music")
                    .executes(ctx -> {
                        ServerCommandSource source = ctx.getSource();
                        source.getWorld().playSound(null, source.getPosition().x, source.getPosition().y,
                                source.getPosition().z, CreatorHorror.HORROR_MUSIC,
                                SoundCategory.AMBIENT, 1.0f, 1.0f);
                        source.sendFeedback(() -> Text.literal("Creator Horror: eerie ambience started."), true);
                        return 1;
                    }))
                .then(CommandManager.literal("remove")
                    .then(CommandManager.argument("targets", EntityArgumentType.entities())
                        .executes(ctx -> {
                            int removed = 0;
                            for (var entity : EntityArgumentType.getEntities(ctx, "targets")) {
                                if (entity instanceof CreatorEntity) { entity.discard(); removed++; }
                            }
                            final int count = removed;
                            ctx.getSource().sendFeedback(() -> Text.literal("Removed " + count + " Creator monster(s)."), true);
                            return removed;
                        })))
            )
        );
    }

    private static int spawn(ServerCommandSource source, double x, double y, double z) {
        ServerWorld world = source.getWorld();
        CreatorEntity entity = CreatorHorror.CREATOR.create(world, SpawnReason.COMMAND);
        if (entity == null) return 0;
        entity.refreshPositionAndAngles(x, y, z, source.getRotation().y, 0);
        entity.setStage(1);
        world.spawnEntity(entity);
        BlockPos pos = entity.getBlockPos();
        source.sendFeedback(() -> Text.literal("Creator spawned at " + pos.getX() + " " + pos.getY() + " " + pos.getZ()), true);
        return 1;
    }
}
