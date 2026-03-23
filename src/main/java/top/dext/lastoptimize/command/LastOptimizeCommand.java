package top.dext.lastoptimize.command;

import static net.minecraft.server.command.CommandManager.literal;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.config.OptimizationTier;

public final class LastOptimizeCommand {
    private LastOptimizeCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
            literal("lastoptimize")
                .then(literal("status").executes(context -> {
                    context.getSource().sendFeedback(
                        () -> Text.literal("LastOptimize tier = " + ConfigManager.getTier().id()),
                        false
                    );
                    return 1;
                }))
                .then(literal("set")
                    .then(setNode(OptimizationTier.LITE))
                    .then(setNode(OptimizationTier.NORMAL))
                    .then(setNode(OptimizationTier.PERFORMANCE))
                    .then(setNode(OptimizationTier.STRICT))
                )
        );
    }

    private static LiteralArgumentBuilder<ServerCommandSource> setNode(OptimizationTier tier) {
        return literal(tier.id()).executes(context -> {
            ConfigManager.setTier(tier);
            context.getSource().sendFeedback(
                () -> Text.literal("LastOptimize switched to " + tier.id() + " (" + ConfigManager.getConfigPath() + ")"),
                true
            );
            return tier.ordinal() + 1;
        });
    }
}
