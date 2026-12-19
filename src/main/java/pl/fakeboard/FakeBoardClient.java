package pl.fakeboard;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.text.Text;

import java.util.LinkedHashMap;
import java.util.Map;

public class FakeBoardClient implements ClientModInitializer {
    /** klucz komendy -> etykieta na scoreboardzie */
    public static final Map<String, String> LABELS = new LinkedHashMap<>();
    /** etykieta -> wartosc ktora ma byc widoczna */
    public static final Map<String, String> OVERRIDES = new LinkedHashMap<>();

    static {
        LABELS.put("kille", "Zab\u00f3jstwa");
        LABELS.put("kasa", "Stan konta");
        LABELS.put("serca", "Serca");
        LABELS.put("smierci", "\u015amierci");
    }

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            var root = ClientCommandManager.literal("fb");

            for (String key : LABELS.keySet()) {
                root.then(ClientCommandManager.literal(key)
                    .then(ClientCommandManager.argument("wartosc", StringArgumentType.word())
                        .executes(ctx -> {
                            String v = StringArgumentType.getString(ctx, "wartosc");
                            OVERRIDES.put(LABELS.get(key), v);
                            ctx.getSource().sendFeedback(Text.literal("[FakeBoard] " + key + " = " + v));
                            return 1;
                        })));
            }

            root.then(ClientCommandManager.literal("reset").executes(ctx -> {
                OVERRIDES.clear();
                ctx.getSource().sendFeedback(Text.literal("[FakeBoard] Przywrocono prawdziwe wartosci."));
                return 1;
            }));

            dispatcher.register(root);
        });
    }
}
