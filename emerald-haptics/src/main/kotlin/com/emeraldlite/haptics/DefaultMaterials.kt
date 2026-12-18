package com.emeraldlite.haptics

object DefaultMaterials {
    val glass = MaterialProfile(
        MaterialType.GLASS,
        "Glass",
        MaterialParams(tension = 0.88f, grain = 0.18f, decay = 0.34f, pitch = 0.92f, colorHex = 0x7CE6C0)
    )
    val water = MaterialProfile(
        MaterialType.WATER,
        "Water",
        MaterialParams(tension = 0.28f, grain = 0.34f, decay = 0.58f, pitch = 0.64f, colorHex = 0x55BCEB)
    )
    val metal = MaterialProfile(
        MaterialType.METAL,
        "Metal",
        MaterialParams(tension = 0.92f, grain = 0.46f, decay = 0.86f, pitch = 0.48f, colorHex = 0xD6B77A)
    )
    val paper = MaterialProfile(
        MaterialType.PAPER,
        "Paper",
        MaterialParams(tension = 0.38f, grain = 0.94f, decay = 0.22f, pitch = 0.42f, colorHex = 0xE2C9A6)
    )

    val all: List<MaterialProfile> = listOf(glass, water, metal, paper)

    fun forType(type: MaterialType): MaterialProfile =
        all.firstOrNull { it.type == type } ?: glass
}
