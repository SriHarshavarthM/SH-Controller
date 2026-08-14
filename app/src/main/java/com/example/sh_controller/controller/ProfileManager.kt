package com.example.sh_controller.controller

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

object ProfileManager {
    private const val PROFILES_DIR = "profiles"
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    private val _currentProfile = MutableStateFlow(ControllerProfile("Default"))
    val currentProfile: StateFlow<ControllerProfile> = _currentProfile.asStateFlow()

    private val _availableProfiles = MutableStateFlow<List<String>>(emptyList())
    val availableProfiles: StateFlow<List<String>> = _availableProfiles.asStateFlow()

    fun init(context: Context) {
        val dir = File(context.filesDir, PROFILES_DIR)
        if (!dir.exists()) dir.mkdirs()
        refreshProfiles(context)
        
        val profiles = _availableProfiles.value
        if (profiles.isEmpty()) {
            saveProfile(context, _currentProfile.value)
        } else {
            loadProfile(context, profiles.first())
        }
    }

    private fun refreshProfiles(context: Context) {
        val dir = File(context.filesDir, PROFILES_DIR)
        _availableProfiles.value = dir.listFiles()
            ?.filter { it.extension == "json" }
            ?.map { it.nameWithoutExtension } ?: emptyList()
    }

    fun saveProfile(context: Context, profile: ControllerProfile) {
        val dir = File(context.filesDir, PROFILES_DIR)
        val file = File(dir, "${profile.name}.json")
        file.writeText(json.encodeToString(profile))
        _currentProfile.value = profile
        refreshProfiles(context)
    }

    fun loadProfile(context: Context, name: String) {
        val dir = File(context.filesDir, PROFILES_DIR)
        val file = File(dir, "$name.json")
        if (file.exists()) {
            try {
                val profile = json.decodeFromString<ControllerProfile>(file.readText())
                _currentProfile.value = profile
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    fun updateComponentPosition(context: Context, id: String, x: Float, y: Float) {
        val profile = _currentProfile.value
        val existing = profile.components.find { it.id == id }
        val newList = if (existing != null) {
            profile.components.map { if (it.id == id) it.copy(x = x, y = y) else it }
        } else {
            profile.components + ComponentLayout(id, x, y)
        }
        saveProfile(context, profile.copy(components = newList))
    }
}
