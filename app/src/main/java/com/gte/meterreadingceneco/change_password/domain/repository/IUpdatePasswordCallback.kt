package com.gte.meterreadingceneco.change_password.domain.repository

interface IUpdatePasswordCallback {
    fun onUpdatePassword(isConfirm:Boolean)
}