import dev.nova.hudfabric.config.*;
import java.nio.file.*;
import java.util.*;
public class SnapshotAudit {
    static void check(boolean ok, String label) { if (!ok) throw new AssertionError(label); System.out.println("PASS "+label); }
    static void reject(Runnable r, String label) { try {r.run();} catch (IllegalArgumentException e) {check(true,label); return;} throw new AssertionError(label); }
    public static void main(String[] args) throws Exception {
        HudFabricConfig source=new HudFabricConfig();
        source.scoreboardAutoWidth=false; source.scoreboardWidth=211; source.scoreboardBackground=0x9A123456;
        source.statsDisplayMode=1; source.cpsDisplayMode=2; source.noteBoardText="private.example";
        String json=HudFabricShareCode.encodeJson(source, Map.of("openEditor","key.keyboard.right.shift"));
        check(!json.contains("private.example") && !json.contains("serverProfiles") && !json.contains("serverBindings"),"private data excluded");
        HudFabricConfig dest=new HudFabricConfig(); dest.noteBoardText="keep";
        var code=HudFabricShareCode.codeFromJson(json);
        check(HudFabricShareCode.validate(code,dest).size()==1 && dest.scoreboardAutoWidth,"validation does not mutate");
        HudFabricShareCode.decodeAndApply(code,dest);
        check(!dest.scoreboardAutoWidth && dest.scoreboardWidth==211 && dest.scoreboardBackground==0x9A123456 && dest.statsDisplayMode==1 && dest.cpsDisplayMode==2 && dest.noteBoardText.equals("keep"),"settings round trip");
        reject(()->HudFabricShareCode.validate("garbage",dest),"invalid code rejected");
        reject(()->HudFabricSettingsFile.parse("{bad",dest),"invalid JSON rejected");
        reject(()->HudFabricSettingsFile.parse("{\"schema\":99,\"settings\":{}}",dest),"unknown schema rejected");
        String full=HudFabricSettingsFile.withProfiles(json,source);
        check(HudFabricSettingsFile.parse(full,dest).profileCount()==0,"settings file round trip");
        var capture=HudFabricConfig.ServerProfile.class.getDeclaredMethod("from",HudFabricConfig.class);
        var apply=HudFabricConfig.ServerProfile.class.getDeclaredMethod("applyTo",HudFabricConfig.class);
        capture.setAccessible(true); apply.setAccessible(true);
        source.crosshairPixels[0]=0xFF123456; source.equipmentWidth=193;
        var profile=(HudFabricConfig.ServerProfile)capture.invoke(null,source);
        HudFabricConfig restored=new HudFabricConfig(); apply.invoke(profile,restored);
        check(!restored.scoreboardAutoWidth && restored.scoreboardWidth==211 && restored.scoreboardBackground==0x9A123456 && restored.equipmentWidth==193 && restored.crosshairPixels[0]==0xFF123456,"server profile module round trip");        Path file=Path.of(System.getProperty("audit.config")).resolve("export.json");
        HudFabricSettingsFile.writeTo(file,full);
        check(HudFabricSettingsFile.readFrom(file).equals(full),"atomic file round trip");
        Path config=file.resolveSibling("hudfabric.json");
        Files.writeString(config,"{\"configVersion\":22,\"scoreboardWidth\":211,\"scoreboardBackground\":-12345}");
        HudFabricConfig loaded=HudFabricConfig.load();
        check(loaded.configVersion==23 && loaded.scoreboardWidth==211 && loaded.scoreboardBackground==-12345 && Files.readString(config).contains("23"),"migration preserves settings");
    }
}
