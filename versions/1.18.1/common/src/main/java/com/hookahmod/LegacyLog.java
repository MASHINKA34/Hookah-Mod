package com.hookahmod;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;

// Use the game's own backend on versions that do not provide an SLF4J binding.
final class LegacyLog {
    private LegacyLog() {}

    static Logger create(String name) {
        String setting = System.getenv("LOG_LEVEL");
        Level level = Level.toLevel(setting, Level.INFO);
        Configurator.setLevel(name, level);
        Logger logger = LogManager.getLogger(name);
        logger.info("Hookahs logging initialized logger={} level={}", name, level);
        return logger;
    }
}
