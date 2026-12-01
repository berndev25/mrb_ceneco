package com.gte.meterreadingceneco.core.util

sealed class ApiResponse<T>(val data: T? = null) {
    class Loading<T>(data: T? = null): ApiResponse<T>(data)
    class Success<T>(data: T?): ApiResponse<T>(data)
    class Error<T>(data: T? = null): ApiResponse<T>(data)
}