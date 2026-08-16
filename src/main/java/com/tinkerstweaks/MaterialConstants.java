package com.tinkerstweaks;

import java.util.Set;

public class MaterialConstants {

    /**
     * Completely banned materials that must not exist in TConstruct at all.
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
        "wood", "bamboo", "bone", "necrotic_bone", "venombone", "blazing_bone",
        "treated_wood", "slimewood", "ironwood", "nahuatl",
        "livingwood", "dreamwood", "archwood", "skyroot", "smogstem_wood", "smogstem", "wigglewood", "yggdrasil", "chorus"
    );

    /**
     * Materials that are strictly handles / organic and cannot have a mining head.
     */
    public static final Set<String> HANDLE_ONLY_MATERIALS = Set.of(
        "wood", "bamboo", "bone", "necrotic_bone", "venombone", "blazing_bone",
        "treated_wood", "slimewood", "ironwood", "nahuatl",
        "livingwood", "dreamwood", "archwood", "skyroot", "smogstem_wood", "smogstem", "wigglewood", "chorus", "rock"
    );

    /**
     * Whitelist of soft/flexible materials permitted to be crafted into tool bindings.
     */
    public static final Set<String> ALLOWED_BINDING_MATERIALS = Set.of(
        "string", "manastring", "leather", "vine", "twisting_vine", "weeping_vine",
        "skyslime_vine", "enderslime_vine", "bloodslime_vine",
        "darkthread", "slimeskin", "ichorskin", "ancient_hide",
        "phantom", "chain", "magmaskin", "silky_cloth"
    );
}
