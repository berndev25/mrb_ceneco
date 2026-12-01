package com.gte.meterreadingceneco.change_password.presentation

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gte.meterreadingceneco.change_password.domain.model.UpdatePasswordModel
import com.gte.meterreadingceneco.change_password.domain.repository.IUpdatePassword
import com.gte.meterreadingceneco.change_password.domain.repository.IUpdatePasswordCallback
import com.gte.meterreadingceneco.change_password.domain.use_case.ValidatePassword
import com.gte.meterreadingceneco.core.ValidationResult
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.main_feature.domain.models.Results
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpdatePasswordViewModel @Inject constructor(
    private val useCase: ValidatePassword,
    private val repository: IUpdatePassword
) : ViewModel()
{

    var updatePasswordApiState = MutableLiveData<ApiResponse<Results>>()

    fun validateData(data: UpdatePasswordModel) : ValidationResult? {
        return useCase.validateForm(data)
    }

    suspend fun updatePassword(token:String,userId:String,data: UpdatePasswordModel) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updatePassword(token, userId, data).map {
                viewModelScope.launch(Dispatchers.Main) {
                    updatePasswordApiState.value = it
                }
            }.launchIn(this)
        }
    }

    fun showUpdatePasswordDialog(context: Context, callback: IUpdatePasswordCallback) {
        useCase.showUpdatePasswordDialog(context, callback)
    }
}