package com.bominventory.ui.screens.scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bominventory.data.repository.ComponentRepository
import com.bominventory.domain.model.Component
import com.bominventory.domain.model.ComponentCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ScanMode {
    BARCODE,
    OCR
}

data class ScannerUiState(
    val scanMode: ScanMode = ScanMode.BARCODE,
    val isScanning: Boolean = false,
    val scannedText: String? = null,
    val detectedComponent: Component? = null,
    val error: String? = null,
    val cameraPermissionGranted: Boolean = false
)

class ScannerViewModel(
    private val componentRepository: ComponentRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()
    
    fun setScanMode(mode: ScanMode) {
        _uiState.value = _uiState.value.copy(
            scanMode = mode,
            scannedText = null,
            detectedComponent = null
        )
    }
    
    fun setCameraPermission(granted: Boolean) {
        _uiState.value = _uiState.value.copy(cameraPermissionGranted = granted)
    }
    
    fun onBarcodeScanned(barcode: String) {
        _uiState.value = _uiState.value.copy(
            scannedText = barcode,
            isScanning = false
        )
        
        // Try to find component by SKU or MPN
        searchComponent(barcode)
    }
    
    fun onTextRecognized(text: String) {
        _uiState.value = _uiState.value.copy(
            scannedText = text,
            isScanning = false
        )
        
        // Parse text to extract component info
        parseComponentFromText(text)
    }
    
    private fun searchComponent(code: String) {
        viewModelScope.launch {
            // Search in local database first
            componentRepository.searchComponents(code).collect { components ->
                if (components.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        detectedComponent = components.first()
                    )
                }
            }
        }
    }
    
    private fun parseComponentFromText(text: String) {
        // Simple parsing logic - can be enhanced with ML
        val component = parseElectronicLabel(text)
        _uiState.value = _uiState.value.copy(detectedComponent = component)
    }
    
    private fun parseElectronicLabel(text: String): Component {
        val lines = text.split("\n").map { it.trim() }.filter { it.isNotBlank() }
        
        var name = ""
        var mpn: String? = null
        var value: String? = null
        var packageType: String? = null
        var category = ComponentCategory.OTHER
        
        for (line in lines) {
            // Try to identify component type
            when {
                line.matches(Regex(".*\\d+[kKmMuUpPnN]?[ΩΩRohm].*", RegexOption.IGNORE_CASE)) -> {
                    category = ComponentCategory.RESISTOR
                    value = line
                }
                line.matches(Regex(".*\\d+[uUnNpPmM]?[fF].*", RegexOption.IGNORE_CASE)) -> {
                    category = ComponentCategory.CAPACITOR
                    value = line
                }
                line.matches(Regex(".*\\d+[uUnNmM]?[hH].*", RegexOption.IGNORE_CASE)) -> {
                    category = ComponentCategory.INDUCTOR
                    value = line
                }
                line.matches(Regex("^(0402|0603|0805|1206|1210|2512|SOT.*|SOIC.*|QFN.*|QFP.*|DIP.*)$", RegexOption.IGNORE_CASE)) -> {
                    packageType = line.uppercase()
                }
                line.matches(Regex("^[A-Z]{2,4}[0-9]{4,}.*$", RegexOption.IGNORE_CASE)) -> {
                    mpn = line
                }
            }
            
            // First meaningful line becomes the name if not set
            if (name.isBlank() && line.length > 3) {
                name = line
            }
        }
        
        if (name.isBlank()) {
            name = mpn ?: "Composant scanné"
        }
        
        return Component(
            name = name,
            mpn = mpn,
            category = category,
            value = value,
            packageType = packageType
        )
    }
    
    fun createComponentFromScan(): Long {
        val component = _uiState.value.detectedComponent ?: return -1
        
        var insertedId = -1L
        viewModelScope.launch {
            insertedId = componentRepository.insertComponent(component)
        }
        return insertedId
    }
    
    fun clearScan() {
        _uiState.value = _uiState.value.copy(
            scannedText = null,
            detectedComponent = null,
            isScanning = true
        )
    }
    
    fun setError(message: String?) {
        _uiState.value = _uiState.value.copy(error = message)
    }
}
