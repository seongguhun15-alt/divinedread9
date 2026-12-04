package com.divinedread.event;

import com.divinedread.DivineDread;
import com.divinedread.godus.GodUsArena;
import com.divinedread.block.WardrobeBlock;
import com.divinedread.entity.DreadMonsters;
import com.divinedread.godus.ChoirTrial;
import com.divinedread.godus.GodUsTrial;
import com.divinedread.hotel.HotelTrial;
import com.divinedread.registry.ModBlocks;
import com.divinedread.registry.ModSounds;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerSetSpawnEvent;
import net.minecraftforge.event.entity.player.SleepingTimeCheckEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

/** Серверные события Пустого Бога и God Us. */
@Mod.EventBusSubscriber(modid = DivineDread.MODID)
public final class DreadEvents {
    private static final String WARNED = "divinedread_warned";

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER
                || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        HollowGodEvent.tick(player);
        GodUsTrial.tick(player);
        WorldEvents.tick(player);
        ChoirTrial.tick(player);
        HotelTrial.tick(player);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        GodUsTrial.onLogin(player);
        ChoirTrial.onLogin(player);
        HotelTrial.onLogin(player);
        if (!PlayerData.persisted(player).getBoolean(WARNED)) {
            PlayerData.persisted(player).putBoolean(WARNED, true);
            player.sendSystemMessage(Component.translatable("message.divinedread.warning")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (HollowGodEvent.isActive(player)) {
                HollowGodEvent.cancel(player);
                HollowGodEvent.setCountdown(player, 3 * 60 * 20);
            }
            GodUsTrial.onLogout(player);
            ChoirTrial.onLogout(player);
            HotelTrial.onLogout(player);
            WorldEvents.cancelDance(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        // Смерть в любом измерении мода: не смерть, а возврат в обычный мир, туда, где поймали
        if (ReturnPoint.isModDimension(player.level().dimension())) {
            event.setCanceled(true);
            player.setHealth(player.getMaxHealth());
            player.clearFire();
            player.removeAllEffects();
            player.getFoodData().setFoodLevel(Math.max(10, player.getFoodData().getFoodLevel()));
            if (!GodUsTrial.onDeath(player) && !ChoirTrial.onDeath(player) && !HotelTrial.onDeath(player)) {
                if (GodUsTrial.isActive(player)) {
                    return; // пойманного Пустым Богом смерть не спасает
                }
                ReturnPoint.restore(player);
            }
            return;
        }
        // Смертельный удар монстра мода: 50% - вместо смерти Forever Hotel
        if (DreadMonsters.isModMonster(event.getSource().getEntity()) && player.getRandom().nextBoolean()) {
            event.setCanceled(true);
            player.setHealth(player.getMaxHealth() * 0.5F);
            HotelTrial.begin(player);
            return;
        }
        HollowGodEvent.cancel(player);
        WorldEvents.cancelDance(player);
    }

    // ------------------------------------------------------------------ шум в измерении Хора

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ChoirTrial.addNoise(player, 14.0F);
        }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getDistance() > 1.5F) {
            ChoirTrial.addNoise(player, Math.min(40.0F, event.getDistance() * 6.0F));
        }
    }

    /** В бункерах Хора и в Отеле стены не ломаются (кроме звоночков Баристы). */
    private static boolean lockedWorld(ServerPlayer player) {
        return !player.isCreative() && (player.level().dimension() == ChoirTrial.CHOIR
                || player.level().dimension() == HotelTrial.HOTEL);
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            if (lockedWorld(player) && !event.getState().is(ModBlocks.SERVICE_BELL.get())) {
                event.setCanceled(true);
                return;
            }
            ChoirTrial.addNoise(player, 25.0F);
        }
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (lockedWorld(player)) {
                event.setCanceled(true);
                return;
            }
            ChoirTrial.addNoise(player, 18.0F);
        }
    }

    // ------------------------------------------------------------------ кровати: спать можно, точку возрождения не меняют

    @SubscribeEvent
    public static void onSleepTime(SleepingTimeCheckEvent event) {
        if (ReturnPoint.isModDimension(event.getEntity().level().dimension())) {
            event.setResult(Event.Result.ALLOW);
        }
    }

    @SubscribeEvent
    public static void onSetSpawn(PlayerSetSpawnEvent event) {
        if (ReturnPoint.isModDimension(event.getEntity().level().dimension())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ChoirTrial.addNoise(player, 12.0F);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlockNoise(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof ServerPlayer player
                && !(event.getLevel().getBlockState(event.getPos()).getBlock() instanceof WardrobeBlock)) {
            ChoirTrial.addNoise(player, 10.0F);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || event.getLevel().dimension() != GodUsTrial.GOD_US
                || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        BlockEntity be = event.getLevel().getBlockEntity(event.getPos());
        if (be instanceof ChestBlockEntity chest && chest.getPersistentData().getBoolean(GodUsArena.STRANGE_TAG)) {
            // Странный сундук щедр, но берёт плату временем.
            chest.getPersistentData().remove(GodUsArena.STRANGE_TAG);
            chest.setChanged();
            GodUsTrial.stealTime(player, 15 * 20);
            player.playNotifySound(ModSounds.WHISPER.get(), SoundSource.HOSTILE, 1.0F, 0.6F);
            player.sendSystemMessage(Component.translatable("message.divinedread.god_us.strange_chest")
                    .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        HollowGodEvent.clearAll();
        GodUsTrial.clearAll();
        WorldEvents.clearAll();
        ChoirTrial.clearAll();
        HotelTrial.clearAll();
    }

    // ------------------------------------------------------------------ команды

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("divinedread")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("hollowgod")
                        .executes(ctx -> summon(ctx, ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> summon(ctx, EntityArgument.getPlayer(ctx, "target")))))
                .then(Commands.literal("godus")
                        .executes(ctx -> godUs(ctx, ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> godUs(ctx, EntityArgument.getPlayer(ctx, "target")))))
                .then(Commands.literal("release")
                        .executes(ctx -> release(ctx, ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> release(ctx, EntityArgument.getPlayer(ctx, "target")))))
                .then(Commands.literal("crosses")
                        .executes(ctx -> {
                            int n = WorldEvents.spawnCrosses(ctx.getSource().getPlayerOrException());
                            ctx.getSource().sendSuccess(() -> Component.translatable("command.divinedread.crosses", n), true);
                            return n;
                        }))
                .then(Commands.literal("choir")
                        .executes(ctx -> choir(ctx, ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> choir(ctx, EntityArgument.getPlayer(ctx, "target")))))
                .then(Commands.literal("bunker")
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            WorldEvents.cancelDance(p);
                            ChoirTrial.begin(p);
                            ctx.getSource().sendSuccess(() -> Component.translatable("command.divinedread.bunker",
                                    p.getDisplayName()), true);
                            return 1;
                        }))
                .then(Commands.literal("hotel")
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            HotelTrial.begin(p);
                            ctx.getSource().sendSuccess(() -> Component.translatable("command.divinedread.hotel",
                                    p.getDisplayName()), true);
                            return 1;
                        }))
                .then(Commands.literal("watcher")
                        .executes(ctx -> {
                            boolean ok = WorldEvents.spawnWatcher(ctx.getSource().getPlayerOrException());
                            return ok ? 1 : 0;
                        }))
                .then(Commands.literal("countdown")
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(1))
                                .executes(ctx -> countdown(ctx, ctx.getSource().getPlayerOrException(),
                                        IntegerArgumentType.getInteger(ctx, "seconds"))))));
    }

    private static int summon(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        if (HollowGodEvent.start(player)) {
            ctx.getSource().sendSuccess(() -> Component.translatable("command.divinedread.hollowgod",
                    player.getDisplayName()), true);
            return 1;
        }
        ctx.getSource().sendFailure(Component.translatable("command.divinedread.hollowgod.fail"));
        return 0;
    }

    private static int godUs(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        HollowGodEvent.cancel(player);
        GodUsTrial.begin(player);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.divinedread.godus",
                player.getDisplayName()), true);
        return 1;
    }

    private static int choir(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        if (WorldEvents.startDance(player)) {
            ctx.getSource().sendSuccess(() -> Component.translatable("command.divinedread.choir",
                    player.getDisplayName()), true);
            return 1;
        }
        ctx.getSource().sendFailure(Component.translatable("command.divinedread.hollowgod.fail"));
        return 0;
    }

    private static int release(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        HollowGodEvent.cancel(player);
        GodUsTrial.release(player);
        WorldEvents.cancelDance(player);
        ChoirTrial.release(player);
        HotelTrial.release(player);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.divinedread.release",
                player.getDisplayName()), true);
        return 1;
    }

    private static int countdown(CommandContext<CommandSourceStack> ctx, ServerPlayer player, int seconds)
            throws CommandSyntaxException {
        HollowGodEvent.setCountdown(player, seconds * 20);
        ctx.getSource().sendSuccess(() -> Component.translatable("command.divinedread.countdown", seconds), true);
        return 1;
    }

    private DreadEvents() {}
}
