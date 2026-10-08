package net.azisaba.advancementfilter

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.util.Collections
import java.util.UUID

class ConfigManager(dataFolder: File) {

    private val file: File = File(dataFolder, "hidden_players.json")
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()
    private val hiddenPlayers: MutableSet<UUID> = Collections.synchronizedSet(HashSet<UUID>())

    init {
        if (!dataFolder.exists()) dataFolder.mkdirs()
        load()
    }

    fun load() {
        if (!file.exists()) return
        try {
            InputStreamReader(Files.newInputStream(file.toPath()), StandardCharsets.UTF_8).use { reader ->
                val loaded = gson.fromJson<Set<UUID>>(reader, object : TypeToken<Set<UUID>>() {}.type)
                if (loaded != null) {
                    hiddenPlayers.clear()
                    hiddenPlayers.addAll(loaded)
                }
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun save() {
        try {
            OutputStreamWriter(Files.newOutputStream(file.toPath()), StandardCharsets.UTF_8).use { writer ->
                gson.toJson(hiddenPlayers, writer)
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun isHidden(uuid: UUID): Boolean {
        return hiddenPlayers.contains(uuid)
    }

    fun toggle(uuid: UUID) {
        if (hiddenPlayers.contains(uuid)) {
            hiddenPlayers.remove(uuid)
        } else {
            hiddenPlayers.add(uuid)
        }
        save()
    }
}
