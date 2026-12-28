package com.northfield.mortiseid.domain.engine

import com.northfield.mortiseid.domain.model.WoodSpeciesId
import com.northfield.mortiseid.domain.model.WoodSpeciesProfile

object WoodTaxonomyCatalog {
    val allSpecies: List<WoodSpeciesProfile> = listOf(
        WoodSpeciesProfile(
            id = WoodSpeciesId.WALNUT,
            commonName = "American Black Walnut",
            botanicalName = "Juglans nigra",
            poreSignature = "Diffuse-to-semi-ring porous with large solitary open pores " +
                "and dark chocolate vessel lines.",
            rayPattern = "Fine, nearly invisible medullary rays; smooth transition " +
                "between heartwood and creamy sapwood.",
            patinaOxidation = "Deepens initially, then lightens gracefully under decades " +
                "of UV exposure into honey-umber tones.",
            uvAmmoniaTell = "Unfaded raw surface beneath pulls or dust boards stays " +
                "purplish-brown while exposed panels warm to amber.",
            peakEraSpan = "1750-1890 & 1950-1975",
            fakeWatchouts = "Stained gumwood or basswood shows tight, uniform pores " +
                "lacking walnut's open fleck.",
            primaryColorHex = 0xFF5A3E2B,
            grainColorHex = 0xFF342014,
        ),
        WoodSpeciesProfile(
            id = WoodSpeciesId.TEAK,
            commonName = "Burmese & Danish Teak",
            botanicalName = "Tectona grandis",
            poreSignature = "Ring-porous with silica-rich golden-brown streaks and " +
                "waxy natural oleoresin sheen.",
            rayPattern = "Distinct dark mineral streaks and straight ribbons under " +
                "quartered veneer cuts.",
            patinaOxidation = "Darkens from raw straw-gold into rich burnished " +
                "cinnamon-bronze with oil oxidation.",
            uvAmmoniaTell = "Water drops bead on unfinished teak; alcohol wipe reveals " +
                "distinct leathery-pepper scent.",
            peakEraSpan = "1948-1978",
            fakeWatchouts = "Afromosia and stained oak lack teak's waxy slip and " +
                "silica sparkle under raking light.",
            primaryColorHex = 0xFFA26534,
            grainColorHex = 0xFF5E3416,
        ),
        WoodSpeciesProfile(
            id = WoodSpeciesId.TIGER_OAK,
            commonName = "Quarter-Sawn Tiger Oak",
            botanicalName = "Quercus alba / rubra",
            poreSignature = "Prominent open earlywood pore rings paired with dramatic " +
                "silvery-amber medullary ray flecks.",
            rayPattern = "Broad, ribbon-like medullary rays flashing perpendicular to " +
                "growth rings when quarter-sawn.",
            patinaOxidation = "Fuming with ammonia vapors produces deep smoky olive-brown; " +
                "orange shellac deepens golden contrast.",
            uvAmmoniaTell = "Back panels remain pale oatmeal while exposed tiger rays " +
                "flash 3D chatoyance as angle shifts.",
            peakEraSpan = "1880-1925",
            fakeWatchouts = "Rotary-cut ash or faux-printed oak lacks true ray depth " +
                "and shifts flat under raking light.",
            primaryColorHex = 0xFF9C6D38,
            grainColorHex = 0xFF5C3D18,
        ),
        WoodSpeciesProfile(
            id = WoodSpeciesId.MAHOGANY,
            commonName = "Cuban & Honduran Mahogany",
            botanicalName = "Swietenia mahagoni / macrophylla",
            poreSignature = "Evenly scattered medium pores often containing tiny " +
                "chalky-white or dark resinous deposits.",
            rayPattern = "Interlocked ribbon stripe figure with silky chatoyant " +
                "luster in quartered cuts.",
            patinaOxidation = "Oxidizes from salmon-pink fresh cut into deep oxblood " +
                "claret and wine-red patina.",
            uvAmmoniaTell = "Protected drawer lips show bright coral-russet compared " +
                "to dark claret exterior rails.",
            peakEraSpan = "1750-1860 & 1900-1940",
            fakeWatchouts = "Philippine lauan/meranti has coarser, splintery pores " +
                "and lacks silky ribbon chatoyance.",
            primaryColorHex = 0xFF702D22,
            grainColorHex = 0xFF3E140E,
        ),
        WoodSpeciesProfile(
            id = WoodSpeciesId.CHERRY,
            commonName = "Pennsylvania Black Cherry",
            botanicalName = "Prunus serotina",
            poreSignature = "Very fine, tight diffuse pores interspersed with " +
                "scattered dark pitch/gum flecks.",
            rayPattern = "Subtle narrow rays creating satiny, glass-smooth surfaces " +
                "without coarse pore texture.",
            patinaOxidation = "Dramatically darkens via photo-oxidation from pale " +
                "salmon to deep burnished ruby-cognac.",
            uvAmmoniaTell = "Shadow lines under brass escutcheons reveal dramatic " +
                "pale peach-tan contrast against aged cherry.",
            peakEraSpan = "1775-1850 & 1935-1975",
            fakeWatchouts = "Stained birch lacks cherry's random dark gum pockets " +
                "and natural warm amber glow.",
            primaryColorHex = 0xFF8C462A,
            grainColorHex = 0xFF512111,
        ),
    )

    fun byId(id: WoodSpeciesId): WoodSpeciesProfile =
        allSpecies.first { it.id == id }
}
