package project.background

data class ApiResponse(
    val success: Boolean,
    val data: List<DataItem>?,
    val message: String?
)

data class DataItem(
    val id: Int,
    val title: String,
    val description: String,
    val updatedAt: String
)

// Simple local data class without Room annotations
data class LocalDataItem(
    val id: Int,
    val title: String,
    val description: String,
    val lastUpdated: Long
)