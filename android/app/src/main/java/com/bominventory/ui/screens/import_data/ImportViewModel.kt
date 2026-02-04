package com.bominventory.ui.screens.import_data

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bominventory.data.repository.ComponentRepository
import com.bominventory.domain.model.Component
import com.bominventory.domain.model.ComponentCategory
import com.bominventory.domain.model.Supplier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ImportType {
    CSV,
    PDF
}

data class ImportUiState(
    val importType: ImportType = ImportType.CSV,
    val selectedSupplier: Supplier = Supplier.DIGIKEY,
    val selectedFileUri: Uri? = null,
    val selectedFileName: String? = null,
    val isProcessing: Boolean = false,
    val parsedComponents: List<Component> = emptyList(),
    val importProgress: Float = 0f,
    val importSuccess: Boolean = false,
    val error: String? = null
)

class ImportViewModel(
    private val componentRepository: ComponentRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()
    
    fun setImportType(type: ImportType) {
        _uiState.value = _uiState.value.copy(
            importType = type,
            selectedFileUri = null,
            selectedFileName = null,
            parsedComponents = emptyList()
        )
    }
    
    fun setSupplier(supplier: Supplier) {
        _uiState.value = _uiState.value.copy(selectedSupplier = supplier)
    }
    
    fun setSelectedFile(uri: Uri, fileName: String) {
        _uiState.value = _uiState.value.copy(
            selectedFileUri = uri,
            selectedFileName = fileName,
            parsedComponents = emptyList()
        )
    }
    
    fun parseFile(fileContent: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessing = true, error = null)
            
            try {
                val components = when (_uiState.value.importType) {
                    ImportType.CSV -> parseCsv(fileContent)
                    ImportType.PDF -> parsePdf(fileContent)
                }
                
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    parsedComponents = components
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    error = "Erreur lors du parsing: ${e.message}"
                )
            }
        }
    }
    
    private fun parseCsv(content: String): List<Component> {
        val lines = content.split("\n").filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()
        
        val header = lines.first().split(",", ";").map { it.trim().lowercase() }
        val dataLines = lines.drop(1)
        
        // Find column indices
        val nameIndex = header.indexOfFirst { it.contains("name") || it.contains("description") || it.contains("nom") }
        val mpnIndex = header.indexOfFirst { it.contains("mpn") || it.contains("part number") || it.contains("mfr") }
        val skuIndex = header.indexOfFirst { it.contains("sku") || it.contains("digi-key") || it.contains("mouser") }
        val qtyIndex = header.indexOfFirst { it.contains("qty") || it.contains("quantity") || it.contains("quantité") }
        val priceIndex = header.indexOfFirst { it.contains("price") || it.contains("prix") || it.contains("unit") }
        val valueIndex = header.indexOfFirst { it.contains("value") || it.contains("valeur") }
        val packageIndex = header.indexOfFirst { it.contains("package") || it.contains("footprint") || it.contains("boîtier") }
        
        return dataLines.mapNotNull { line ->
            try {
                val columns = line.split(",", ";").map { it.trim() }
                
                val name = if (nameIndex >= 0 && nameIndex < columns.size) columns[nameIndex] else ""
                val mpn = if (mpnIndex >= 0 && mpnIndex < columns.size) columns[mpnIndex].ifBlank { null } else null
                val sku = if (skuIndex >= 0 && skuIndex < columns.size) columns[skuIndex].ifBlank { null } else null
                val quantity = if (qtyIndex >= 0 && qtyIndex < columns.size) columns[qtyIndex].toIntOrNull() ?: 0 else 0
                val value = if (valueIndex >= 0 && valueIndex < columns.size) columns[valueIndex].ifBlank { null } else null
                val packageType = if (packageIndex >= 0 && packageIndex < columns.size) columns[packageIndex].ifBlank { null } else null
                
                if (name.isBlank() && mpn.isNullOrBlank()) return@mapNotNull null
                
                Component(
                    name = name.ifBlank { mpn ?: "Composant" },
                    mpn = mpn,
                    sku = sku,
                    quantity = quantity,
                    value = value,
                    packageType = packageType,
                    category = detectCategory(name, value)
                )
            } catch (e: Exception) {
                null
            }
        }
    }
    
    private fun parsePdf(content: String): List<Component> {
        // PDF parsing will be handled differently with PDFBox
        // This is a placeholder for extracted text content
        return parseCsv(content)
    }
    
    private fun detectCategory(name: String, value: String?): ComponentCategory {
        val searchText = "$name ${value ?: ""}".lowercase()
        
        return when {
            searchText.contains("resistor") || searchText.contains("résistance") || 
                searchText.matches(Regex(".*\\d+[kKmM]?\\s*[ΩΩohm].*")) -> ComponentCategory.RESISTOR
            searchText.contains("capacitor") || searchText.contains("condensateur") ||
                searchText.matches(Regex(".*\\d+[uUnNpPmM]?\\s*[fF].*")) -> ComponentCategory.CAPACITOR
            searchText.contains("inductor") || searchText.contains("inductance") ||
                searchText.matches(Regex(".*\\d+[uUnNmM]?\\s*[hH].*")) -> ComponentCategory.INDUCTOR
            searchText.contains("diode") -> ComponentCategory.DIODE
            searchText.contains("transistor") || searchText.contains("mosfet") || 
                searchText.contains("bjt") -> ComponentCategory.TRANSISTOR
            searchText.contains("ic") || searchText.contains("microcontroller") ||
                searchText.contains("mcu") || searchText.contains("op-amp") -> ComponentCategory.IC
            searchText.contains("connector") || searchText.contains("connecteur") ||
                searchText.contains("header") -> ComponentCategory.CONNECTOR
            searchText.contains("crystal") || searchText.contains("oscillator") -> ComponentCategory.CRYSTAL
            searchText.contains("led") -> ComponentCategory.LED
            searchText.contains("switch") || searchText.contains("button") -> ComponentCategory.SWITCH
            searchText.contains("fuse") || searchText.contains("fusible") -> ComponentCategory.FUSE
            searchText.contains("relay") || searchText.contains("relais") -> ComponentCategory.RELAY
            searchText.contains("sensor") || searchText.contains("capteur") -> ComponentCategory.SENSOR
            searchText.contains("module") -> ComponentCategory.MODULE
            else -> ComponentCategory.OTHER
        }
    }
    
    fun importComponents() {
        viewModelScope.launch {
            val components = _uiState.value.parsedComponents
            if (components.isEmpty()) return@launch
            
            _uiState.value = _uiState.value.copy(isProcessing = true, importProgress = 0f)
            
            try {
                componentRepository.insertComponents(components)
                
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    importProgress = 1f,
                    importSuccess = true,
                    parsedComponents = emptyList(),
                    selectedFileUri = null,
                    selectedFileName = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isProcessing = false,
                    error = "Erreur lors de l'import: ${e.message}"
                )
            }
        }
    }
    
    fun clearImport() {
        _uiState.value = ImportUiState()
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun clearSuccess() {
        _uiState.value = _uiState.value.copy(importSuccess = false)
    }
}
