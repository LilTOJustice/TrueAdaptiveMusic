package liltojustice.trueadaptivemusic.client.cache

import io.github.classgraph.ClassGraph
import liltojustice.trueadaptivemusic.Logger
import liltojustice.trueadaptivemusic.client.cache.ticker.types.LastNonRiverBiomeCacheTicker
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.core.Holder
import net.minecraft.world.level.biome.Biome

object TAMClientCache {
    val screenClasses: List<String>
        get() {
            return (screenClassCache ?: try {
                ClassGraph()
                    .enableClassInfo()
                    .enableClassLoaders(Screen::class.java.classLoader)
                    .scan()
                    .getAllSubclasses(Screen::class.java)
                    .mapNotNull { it.name }
            } catch (t: Throwable) {
                Logger.logError(
                    "Failed to get Screen subtypes for Screen predicate." +
                            "\nError: ${t.message}\n${t.stackTraceToString()}"
                )

                emptyList()
            }).also { screenClassCache = it }
        }

    val lastNonRiverBiome: Holder<Biome>?
        get() = lastNonRiverBiomeCacheTicker.getValue()

    val playerCombatantTracker = PlayerCombatTracker()

    private var initialized = false
    private var lastNonRiverBiomeCacheTicker = LastNonRiverBiomeCacheTicker()
    private var screenClassCache: List<String>? = null

    fun init() {
        if (initialized) {
            return
        }

        initialized = true
    }

    fun tick() {
        val minecraft = Minecraft.getInstance()
        lastNonRiverBiomeCacheTicker.tick(minecraft)
    }
}