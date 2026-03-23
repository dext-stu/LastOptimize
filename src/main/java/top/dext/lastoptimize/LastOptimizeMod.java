package top.dext.lastoptimize;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.dext.lastoptimize.command.LastOptimizeCommand;
import top.dext.lastoptimize.config.ConfigManager;
import top.dext.lastoptimize.logic.LastOptimizeServerController;

public final class LastOptimizeMod implements ModInitializer {
    public static final String MOD_ID = "lastoptimize";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final LastOptimizeServerController SERVER_CONTROLLER = new LastOptimizeServerController();

    @Override
    public void onInitialize() {
        ConfigManager.load();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            LastOptimizeCommand.register(dispatcher)
        );
        ServerTickEvents.END_WORLD_TICK.register(SERVER_CONTROLLER::onEndWorldTick);

        LOGGER.info("Last Optimize initialized with tier {}", ConfigManager.getTier().id());
    }
}
