package com.tinkerstweaks;

import java.util.Set;

public class MaterialConstants {

    /**
     * Banned materials that are hidden and stripped of stats (kept in registry so TC3 tags/redirects stay intact).
     */
    public static final Set<String> BANNED_MATERIALS = Set.of(
        "livingrock",
        "whitestone",
        "seared_stone",
        "scorched_stone"
    );

    /**
     * Whitelist of organic materials permitted to be crafted into basic tool handles.
     */
    public static final Set<String> ALLOWED_HANDLE_MATERIALS = Set.of(
        "wood", "bamboo", "bone", "necrotic_bone", "venombone", "blazing_bone", "blazewood",
        "treated_wood", "slimewood", "plated_slimewood", "ironwood", "nahuatl",
        "livingwood", "dreamwood", "archwood", "skyroot", "smogstem_wood", "smogstem", "wigglewood", "yggdrasil", "chorus"
    );

    /**
     * Materials that are strictly handles / organic (or fragile rock) and cannot have a mining head.
     */
    public static final Set<String> HANDLE_ONLY_MATERIALS = Set.of(
        "wood", "bamboo", "bone", "necrotic_bone", "venombone", "blazing_bone", "blazewood",
        "treated_wood", "slimewood", "plated_slimewood", "ironwood", "nahuatl",
        "livingwood", "dreamwood", "archwood", "skyroot", "smogstem_wood", "smogstem", "wigglewood", "yggdrasil", "chorus", "rock"
    );

    /**
     * Whitelist of soft/flexible materials permitted to be crafted into tool bindings.
     */
    public static final Set<String> ALLOWED_BINDING_MATERIALS = Set.of(
        "string", "manastring", "leather", "vine", "twisting_vine", "weeping_vine",
        "skyslime_vine", "enderslime_vine", "bloodslime_vine",
        "darkthread", "slimeskin", "skyslimeskin", "enderslimeskin", "ichorskin",
        "ancient_hide", "jeweled_hide",
        "phantom", "chain", "magmaskin", "silky_cloth"
    );

    public static boolean isAllowedOrganicHandle(String matPath) {
        if (matPath == null) return false;
        return ALLOWED_HANDLE_MATERIALS.contains(matPath)
                || matPath.endsWith("_wood")
                || matPath.endsWith("_bone");
    }

    public static boolean isHandleOnly(String matPath) {
        if (matPath == null) return false;
        return HANDLE_ONLY_MATERIALS.contains(matPath)
                || matPath.endsWith("_wood")
                || matPath.endsWith("_bone");
    }

    public static boolean isAllowedBinding(String matPath) {
        if (matPath == null) return false;
        return ALLOWED_BINDING_MATERIALS.contains(matPath)
                || matPath.endsWith("slimeskin")
                || matPath.endsWith("_vine")
                || matPath.endsWith("_hide");
    }
}
