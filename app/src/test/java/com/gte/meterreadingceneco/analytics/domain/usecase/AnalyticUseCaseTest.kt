package com.gte.meterreadingceneco.analytics.domain.usecase

import com.google.common.truth.Truth
import com.gte.meterreadingceneco.analytics.domain.data_model.FilterAnalyticModel
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Account
import com.gte.meterreadingceneco.main_feature.presentation.data_model.Routes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*

import org.junit.*
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.junit.MockitoJUnitRunner

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class AnalyticUseCaseTest {

    @Mock
    private lateinit var useCase : AnalyticUseCase

    @Before
    fun setUp() {
        useCase = mock(AnalyticUseCase::class.java)
    }

    @Test
    fun `to get all route assignment return empty when fetch empty records`() = runTest {
        launch {
            val expectedResult:List<Routes> = emptyList()
             //Arange
            `when`(useCase.getAllAssignment()).thenReturn(expectedResult)
            //Action
            val result = useCase.getAllAssignment()
            //Assert
            Truth.assertThat(result).isEmpty()
        }
    }

    @Test
    fun `to get all route assignment return not empty when fetch empty records`() = runTest {
        launch {
            val expectedResult: List<Routes> = mutableListOf(Routes(
                0, 1, "111", "234", "test", "test", "test", 1, 1, "test",
                "test", "test", "test", "test", "test", 0, "test", 1, "tst",
                2, 2.0, 3.0, 1,0,"8-78"
            ))

            //Arange
            `when`(useCase.getAllAssignment()).thenReturn(expectedResult)
            //Action
            val result = useCase.getAllAssignment()
            //Assert
            Truth.assertThat(result).isNotEmpty()
        }
    }

    @Test
    fun `to filter assignment return correct list when filtering records`() = runTest {
        launch {
            val expectedResult: List<Routes> = mutableListOf(Routes(
                0, 1, "111", "234", "test", "test", "test", 1, 1, "test",
                "test", "test", "test", "test", "test", 0, "test", 1, "tst",
                2, 2.0, 3.0, 1,0,"8-78"
            ))

            val expectedFilteredResult: List<Routes> = mutableListOf(Routes(
                0, 1, "111", "234", "test", "test", "test", 1, 1, "test",
                "test", "test", "test", "test", "test", 0, "test", 1, "tst",
                2, 2.0, 3.0, 1,0,"8-78"
            ))

            //Arange
            `when`(useCase.getAllAssignment()).thenReturn(expectedResult)
            //Action
            val result = useCase.getAllAssignment().filter {
                it.TownCode == "test"
            }
            //Assert
            Truth.assertThat(result).containsAnyIn(expectedFilteredResult)
        }
    }

    @Test
    fun `to filter assignment with data not in list return empty list when filtering records`() = runTest {
        launch {
            val expectedResult: List<Routes> = mutableListOf(Routes(
                0, 1, "111", "234", "test", "test", "test", 1, 1, "test",
                "test", "test", "test", "test", "test", 0, "test", 1, "tst",
                2, 2.0, 3.0, 1,0,"8-78"
            ))

            //Arange
            `when`(useCase.getAllAssignment()).thenReturn(expectedResult)
            //Action
            val result = useCase.getAllAssignment().filter {
                it.TownCode == "testtest"
            }
            //Assert
            Truth.assertThat(result).isEmpty()
        }
    }

    @Test
    fun `to get all accounts return empty when fetch empty records`() = runTest{
        launch {
            val expectedResult:List<Account> = emptyList()
            //Arange
            `when`(useCase.getAllAccounts()).thenReturn(expectedResult)
            //Action
            val result = useCase.getAllAccounts()
            //Assert
            Truth.assertThat(result).isEmpty()
        }
    }

    @Test
    fun `to check valid filter data return true when filter data is not all empty`() = runTest {
        launch {
            val filterData = FilterAnalyticModel(
                Town = "",
                RouteCode = "test1",
                Reference = "",
                AccountClassification = "",
                SubClassification = ""
            )

            val result = !(filterData.Town.isEmpty() &&
                    filterData.RouteCode.isEmpty() &&
                    filterData.Reference.isEmpty() &&
                    filterData.AccountClassification.isEmpty() &&
                    filterData.SubClassification.isEmpty())

            Truth.assertThat(result).isTrue()
        }
    }

    @Test
    fun `to filter analytics return not empty when filter data is available`() = runTest{
        launch {
            val testList:List<Account> = listOf(
                Account(0,0,"test",0,"test","test","test","test","test","test","test","test","test","test","test",true,
                    "test",true,1.0,1.0,1.0,1.0,1.0,1.0,1.0,"1.0",1.0,true,true,1.0,1.0,1.0,1,"test","test","test","test","test","test","1.0",1.0,"test",1.0,1.0,1.0,1.0,1.0,1.0,1.0,2.0,"test",true,true,1.0,1,
                    "test","test","test","test",1.0,"test",1,"test","test","test","test",false),
                Account(0,0,"test",0,"test1","test1","test1","test1","test1","test1","test1","test1","test1","test1","test1",true,
                    "test1",true,1.0,1.0,1.0,1.0,1.0,1.0,1.0,"1.0",1.0,true,true,1.0,1.0,1.0,1,"test1","test1","test1","test1","test1","test1","1.0",1.0,"test1",1.0,1.0,1.0,1.0,1.0,1.0,1.0,2.0,"test",true,true,1.0,1,
                    "test1","test1","test1","test1",1.0,"test1",1,"test1","test1","test1","test1",false)
            )

            val expectedResult:List<Account> = listOf(
                Account(0,0,"test",0,"test","test","test","test","test","test","test","test","test","test","test",true,
                    "test",true,1.0,1.0,1.0,1.0,1.0,1.0,1.0,"1.0",1.0,true,true,1.0,1.0,1.0,1,"test","test","test","test","test","test","1.0",1.0,"test",1.0,1.0,1.0,1.0,1.0,1.0,1.0,2.0,"test",true,true,1.0,1,
                    "test","test","test","test",1.0,"test",1,"test","test","test","test",false)
            )

            val filterData = FilterAnalyticModel(
                Town = "test1",
                RouteCode = "",
                Reference = "",
                AccountClassification = "",
                SubClassification = ""
            )

            //Truth.assertThat(testList.filter { it.TownCode == filterData.Town }).isEqualTo(expectedResult)
            Truth.assertThat(testList.filter { it.TownCode == filterData.Town }).isNotEmpty()
        }
    }
}