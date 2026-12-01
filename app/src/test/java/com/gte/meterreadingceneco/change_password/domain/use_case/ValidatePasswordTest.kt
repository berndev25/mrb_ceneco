package com.gte.meterreadingceneco.change_password.domain.use_case

import com.google.common.truth.Truth
import com.gte.meterreadingceneco.change_password.domain.model.UpdatePasswordModel
import com.gte.meterreadingceneco.core.ValidationResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Before
import org.junit.Test

import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
internal class ValidatePasswordTest {
    @Mock
    private lateinit var useCase: ValidatePassword

    @Before
    fun setUp() {
        useCase = Mockito.mock(ValidatePassword::class.java)
    }

    @Test
    fun validateForm() {
        //TEST CASE 1 - pass correct data then return valid
        //
        val data = UpdatePasswordModel(
            "passwordold",
            "password",
            "password")
        val expectedResult = ValidationResult(
            message = "valid",
            isValid = true
        )

        //Arange
        Mockito.`when`(useCase.validateForm(data)).thenReturn(expectedResult)
        //Action
        val result = useCase.validateForm(data)
        //Assert
        Truth.assertThat(result!!.isValid).isTrue()

        //TEST CASE 2 - pass not match data then return invalid
        //
        val data2 = UpdatePasswordModel(
            "passwordold",
            "password2",
            "password")
        val expectedResult2 = ValidationResult(
            message = "invalid",
            isValid = false
        )

        //Arange
        Mockito.`when`(useCase.validateForm(data2)).thenReturn(expectedResult2)
        //Action
        val result2 = useCase.validateForm(data2)
        //Assert
        Truth.assertThat(result2!!.isValid).isFalse()
    }
}