package com.divinedread.event;

import com.divinedread.DivineDread;
import com.divinedread.godus.GodUsArena;
import com.divinedread.godus.GodUsTrial;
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
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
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
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        GodUsTrial.onLogin(player);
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
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (GodUsTrial.onDeath(player)) {
            event.setCanceled(true);
            return;
        }
        HollowGodEvent.cancel(player);
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || event.getLevel().dimension() != GodUsTrial.GOD_US
                || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (event.getLevel().getBlockState(event.getPos()).getBlock() instanceof BedBlock) {
            // В God Us не спят. Кровать ещё тёплая.
            player.displayClientMessage(Component.translatable("message.divinedread.god_us.bed")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC), true);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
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

    private static int release(CommandContext<CommandSourceStack> ctx, ServerPlayer player) {
        HollowGodEvent.cancel(player);
        GodUsTrial.release(player);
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
