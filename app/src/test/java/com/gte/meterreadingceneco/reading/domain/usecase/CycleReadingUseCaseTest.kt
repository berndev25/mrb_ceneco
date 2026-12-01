package com.gte.meterreadingceneco.reading.domain.usecase

import com.google.common.truth.Truth
import com.gte.meterreadingceneco.main_feature.domain.use_case.CycleReadingUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
internal class CycleReadingUseCaseTest {

    @Mock
    private lateinit var useCase : CycleReadingUseCase

    @Before
    fun setUp() {
        useCase = Mockito.mock(CycleReadingUseCase::class.java)
    }

    @Test
    fun isCycleReading() {
        //TEST CASE 1
        //Arange
        Mockito.`when`(useCase.isCycleReading(9995.00, 40.00)).thenReturn(true)
        //Action
        val result1 = useCase.isCycleReading(9995.00,40.00)
        //Assert
        Truth.assertThat(result1).isTrue()

        //TEST CASE 2
        //Arange
        Mockito.`when`(useCase.isCycleReading(9800.00, 9970.00)).thenReturn(false)
        //Action
        val result2 = useCase.isCycleReading(9800.00, 9970.00)
        //Assert
        Truth.assertThat(result2).isFalse()
    }

    @Test
    fun getMeterMaxDigit() {
        //TEST CASE 1
        //Arange
        Mockito.`when`(useCase.getMeterMaxDigit(9800.00)).thenReturn(4)
        //Action
        val result1 = useCase.getMeterMaxDigit(9800.00)
        //Assert
        Truth.assertThat(result1).isEqualTo(4)

        //TEST CASE 2
        //Arange
        Mockito.`when`(useCase.getMeterMaxDigit(99900.00)).thenReturn(5)
        //Action
        val result2 = useCase.getMeterMaxDigit(99900.00)
        //Assert
        Truth.assertThat(result2).isEqualTo(5)
    }

    @Test
    fun getCycleConsumption() {
        //TEST CASE 1
        var prev = 99990.00
        var pres = 50.00
        var maxDigit = 5
        val expectedResult1 = (99999 - prev) + pres
        //Arange
        Mockito.`when`(useCase.getCycleConsumption(prev,pres,maxDigit)).thenReturn(expectedResult1)
        //Action
        val result1 = useCase.getCycleConsumption(prev,pres,maxDigit)
        //Assert
        Truth.assertThat(result1).isEqualTo(expectedResult1)

        //TEST 2
        prev = 999990.00
        pres = 50.00
        maxDigit = 6
        val expectedResult2 = (999999 - prev) + pres
        //Arange
        Mockito.`when`(useCase.getCycleConsumption(prev,pres,maxDigit)).thenReturn(expectedResult2)
        //Action
        val result2 = useCase.getCycleConsumption(prev,pres,maxDigit)
        //Assert
        Truth.assertThat(result2).isEqualTo(expectedResult2)
    }
}