package net.fabricmc.loader.api;
import java.nio.file.Path;
public interface FabricLoader {
    static FabricLoader getInstance() { return () -> Path.of(System.getProperty("audit.config")); }
    Path getConfigDir();
}
