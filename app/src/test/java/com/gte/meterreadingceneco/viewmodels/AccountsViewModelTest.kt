package com.gte.meterreadingceneco.viewmodels


import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.gte.meterreadingceneco.coroutines.MainCoroutineRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock


@ExperimentalCoroutinesApi
class AccountsViewModelTest {

    //use this rule to wait previous task to execute
    @get:Rule
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    //user this rule bec. real class use coroutines, in test class don't have coroutine
    @get:Rule
    var mainCoroutineRule = MainCoroutineRule()

//    private val mockAccountRepository: AccountsRepository = mock(AccountsRepository::class.java)
//
//    private lateinit var accountsViewModel: AccountsViewModel
//    @Before
//    fun setUp() {
//        accountsViewModel = AccountsViewModel(mockAccountRepository)
//    }
//
//    @Test
//    fun `check account if not exist`() = runBlocking {
//        val accounts: AccountModelTest? = mockAccountRepository.searchAccountTest("00000")
//        assertThat(accounts).isNull()
//    }
//
//    @Test
//    fun `check if inserted`() = runBlocking {
//        val account = AccountModelTest("0000","1","2","2")
//        accountsViewModel.insertAccount(account)
//    }

}