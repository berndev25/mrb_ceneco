package com.gte.meterreadingceneco.change_password.domain.use_case

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.gte.meterreadingceneco.change_password.domain.model.UpdatePasswordModel
import com.gte.meterreadingceneco.change_password.domain.repository.IUpdatePasswordCallback
import com.gte.meterreadingceneco.core.ValidationForm
import com.gte.meterreadingceneco.core.ValidationResult
import javax.inject.Inject

class ValidatePassword @Inject constructor(): ValidationForm() {
    override fun <T> validateForm(data: T): ValidationResult? {
        var result: ValidationResult? = null
        if(data is UpdatePasswordModel) {
            if(data.OldPassword.isEmpty()) {
                result = ValidationResult(
                    message = "Requires old password",
                    isValid = false
                )
            }else if(data.NewPassword.isEmpty()) {
                result = ValidationResult(
                    message = "Requires new password",
                    isValid = false
                )
            }else if(data.ConfirmPassword.isEmpty()){
                result = ValidationResult(
                    message = "Requires confirm password",
                    isValid = false
                )
            } else if(data.NewPassword != data.ConfirmPassword) {
                result = ValidationResult(
                    message = "Password did not match.",
                    isValid = false
                )
            }else{
                result = ValidationResult(
                    message = "success",
                    isValid = true
                )
            }
        }

        return result
    }

    fun showUpdatePasswordDialog(context: Context, callback: IUpdatePasswordCallback) {
        val dialog = MaterialAlertDialogBuilder(context)
        dialog.setTitle("Hi,")
        dialog.setMessage("Do you want to update your password?")
        dialog.setCancelable(false)
        dialog.setPositiveButton("Yes") { d, _ ->
            d.dismiss()
            callback.onUpdatePassword(true)
        }
        dialog.setNegativeButton("No") { d, _ ->
            d.dismiss()
            callback.onUpdatePassword(false)
        }
        dialog.show()
    }
}