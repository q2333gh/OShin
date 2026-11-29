package com.suqi8.oshin.ui.mainscreen

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.highcapable.yukihookapi.YukiHookAPI
import com.suqi8.oshin.R
import com.suqi8.oshin.data.repository.FeatureRepository
import com.suqi8.oshin.ui.mainscreen.module.SearchableItem
import com.suqi8.oshin.utils.AllowedRootCommand
import com.suqi8.oshin.utils.RouteFormatter
import com.suqi8.oshin.utils.executeCommand
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

// --- 数据模型 ---

enum class Status { LOADING, SUCCESS, ERROR, WARNING }

data class ModuleStatus(val status: Status, val message: String = "")
data class RootStatus(val status: Status, val version: String = "")
data class FridaStatus(val status: Status, val version: String = "")

data class DeviceInfo(
    val country: String,
    val androidVersion: String,
    val sdkVersion: String,
    val systemVersion: String,
    val designCapacity: Int,
    val currentCapacity: Int,
    val fullCapacity: Int,
    val batteryHealthDisplay: String,
    val batteryHealthRaw: String,
    val batteryHealthPercent: Float,
    val calculatedHealth: Float,
    val cycleCount: Int,
    val chipSoc: Int,
    val batteryDetailsLoaded: Boolean = false
)

data class HighlightFeature(
    val searchableItem: SearchableItem,
    val formattedRoute: String
)

data class HomeUiState(
    val moduleStatus: ModuleStatus = ModuleStatus(Status.LOADING),
    val rootStatus: RootStatus = RootStatus(Status.LOADING),
    val fridaStatus: FridaStatus = FridaStatus(Status.ERROR, "未连接"),
    val deviceInfo: DeviceInfo? = null,
    val randomFeatures: List<HighlightFeature> = emptyList(),
    val isBatteryLoading: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val featureRepository: FeatureRepository,
    private val routeFormatter: RouteFormatter
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadAllData()
        loadRandomFeatures()
    }

    private fun loadAllData() {
        viewModelScope.launch {
            coroutineScope {
                launch {
                    val status = getModuleStatus()
                    _uiState.update { it.copy(moduleStatus = status) }
                }
                launch {
                    val status = getRootStatus()
                    _uiState.update { it.copy(rootStatus = status) }
                }
                launch {
                    // Basic device info only — no silent battery sysfs harvest on home load
                    val info = getBasicDeviceInfo()
                    _uiState.update { it.copy(deviceInfo = info) }
                }
            }
        }
    }

    private fun loadRandomFeatures() {
        viewModelScope.launch {
            val allItems = featureRepository.getAllSearchableItems()
            val highlightFeatures = allItems.shuffled().map { item ->
                val routeId = item.route.substringAfter("feature/")
                val formattedRoute = routeFormatter.formatRouteAsBreadcrumb(routeId)
                HighlightFeature(
                    searchableItem = item,
                    formattedRoute = formattedRoute
                )
            }
            _uiState.update { it.copy(randomFeatures = highlightFeatures) }
        }
    }

    /** Opt-in: user must tap to read battery metrics via whitelisted root sysfs command. */
    fun loadBatteryDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isBatteryLoading = true) }
            val current = _uiState.value.deviceInfo ?: getBasicDeviceInfo()
            val withBattery = enrichWithBatteryInfo(current)
            _uiState.update { it.copy(deviceInfo = withBattery, isBatteryLoading = false) }
        }
    }

    private suspend fun getModuleStatus(): ModuleStatus = withContext(Dispatchers.Default) {
        if (YukiHookAPI.Status.isModuleActive) {
            ModuleStatus(Status.SUCCESS, "SUCCESS")
        } else {
            ModuleStatus(Status.ERROR, context.getString(R.string.status_module_error_inactive))
        }
    }

    private suspend fun getRootStatus(): RootStatus = withContext(Dispatchers.IO) {
        try {
            val ping = executeCommand(AllowedRootCommand.PingRoot)
            if (ping.contains("Connected")) {
                val ksuVersion = executeCommand(AllowedRootCommand.KernelSuVersion)
                val version = if (ksuVersion.isNotEmpty()) {
                    context.getString(R.string.status_root_version_kernelsu, ksuVersion)
                } else {
                    context.getString(
                        R.string.status_root_version_magisk,
                        executeCommand(AllowedRootCommand.MagiskVersion)
                    )
                }
                RootStatus(Status.SUCCESS, version.trim())
            } else {
                RootStatus(Status.ERROR, context.getString(R.string.status_root_error_denied))
            }
        } catch (e: Exception) {
            RootStatus(Status.ERROR, context.getString(R.string.status_root_error_unavailable))
        }
    }

    private suspend fun getBasicDeviceInfo(): DeviceInfo = withContext(Dispatchers.IO) {
        DeviceInfo(
            country = mapNvidToCountry(getSystemProperty("ro.build.oplus_nv_id")),
            batteryHealthDisplay = context.getString(R.string.battery_health_unknown),
            batteryHealthRaw = "—",
            batteryHealthPercent = 0f,
            calculatedHealth = 0f,
            cycleCount = 0,
            androidVersion = Build.VERSION.RELEASE,
            sdkVersion = Build.VERSION.SDK_INT.toString(),
            systemVersion = Build.DISPLAY,
            designCapacity = 0,
            currentCapacity = 0,
            fullCapacity = 0,
            chipSoc = 0,
            batteryDetailsLoaded = false
        )
    }

    private suspend fun enrichWithBatteryInfo(base: DeviceInfo): DeviceInfo = withContext(Dispatchers.IO) {
        val rawData = executeCommand(AllowedRootCommand.ReadBatterySysfs)
        val dataMap = rawData.lines()
            .filter { it.contains("=") }
            .associate {
                val parts = it.split("=", limit = 2)
                parts[0] to parts.getOrElse(1) { "" }
            }

        val chargeFull0 = dataMap["charge_full"]?.toIntOrNull() ?: 0
        val chargeFull1 = dataMap["charge_counter"]?.toIntOrNull() ?: 0
        val currentCapacity = (if (chargeFull0 != 0) chargeFull0 else chargeFull1) / 1000
        val fullCapacity = dataMap["fcc"]?.toIntOrNull() ?: 0
        val soh = dataMap["soh"]?.toFloatOrNull() ?: 0f
        val cycleCount = dataMap["cc"]?.toIntOrNull() ?: 0
        val designCapacity = (dataMap["charge_full_design"]?.toIntOrNull() ?: 0) / 1000
        val healthRaw = dataMap["health"]?.trim()?.ifBlank { "Unknown" } ?: "Unknown"
        val chipSoc = dataMap["chip_soc"]?.toIntOrNull() ?: 0
        val calculatedHealth = if (designCapacity > 0 && fullCapacity > 0) {
            (fullCapacity.toFloat() / designCapacity.toFloat()) * 100f
        } else 0f

        base.copy(
            designCapacity = designCapacity,
            currentCapacity = currentCapacity,
            fullCapacity = fullCapacity,
            batteryHealthDisplay = mapHealthToString(healthRaw),
            batteryHealthRaw = healthRaw,
            batteryHealthPercent = soh,
            calculatedHealth = calculatedHealth,
            cycleCount = cycleCount,
            chipSoc = chipSoc,
            batteryDetailsLoaded = true
        )
    }

    private fun mapNvidToCountry(nvid: String): String = when (nvid) {
        "10010111" -> context.getString(R.string.nvid_CN)
        "00011010" -> context.getString(R.string.nvid_TW)
        "00110111" -> context.getString(R.string.nvid_RU)
        "01000100" -> context.getString(R.string.nvid_GDPR_EU)
        "10001101" -> context.getString(R.string.nvid_GDPR_Europe)
        "00011011" -> context.getString(R.string.nvid_IN)
        "00110011" -> context.getString(R.string.nvid_ID)
        "00111000" -> context.getString(R.string.nvid_MY)
        "00111001" -> context.getString(R.string.nvid_TH)
        "00111110" -> context.getString(R.string.nvid_PH)
        "10000011" -> context.getString(R.string.nvid_SA)
        "10011010" -> context.getString(R.string.nvid_LATAM)
        "10011110" -> context.getString(R.string.nvid_BR)
        "10100110" -> context.getString(R.string.nvid_ME)
        else -> context.getString(R.string.nvid_unknown, nvid)
    }

    private fun mapHealthToString(health: String): String = when (health) {
        "Good" -> context.getString(R.string.battery_health_good)
        "Overheat" -> context.getString(R.string.battery_health_overheat)
        "Dead" -> context.getString(R.string.battery_health_dead)
        "Over Voltage" -> context.getString(R.string.battery_health_over_voltage)
        "Cold" -> context.getString(R.string.battery_health_cold)
        "Unknown" -> context.getString(R.string.battery_health_unknown)
        else -> context.getString(R.string.battery_health_not_found)
    }

    @SuppressLint("PrivateApi")
    private fun getSystemProperty(name: String): String {
        return try {
            Class.forName("android.os.SystemProperties").getMethod("get", String::class.java)
                .invoke(null, name) as String
        } catch (e: Exception) {
            "null"
        }
    }
}
