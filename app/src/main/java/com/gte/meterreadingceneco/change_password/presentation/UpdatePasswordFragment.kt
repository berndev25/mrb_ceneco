package com.gte.meterreadingceneco.change_password.presentation

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import com.gte.meterreadingceneco.R
import com.gte.meterreadingceneco.change_password.domain.model.UpdatePasswordModel
import com.gte.meterreadingceneco.core.util.ApiResponse
import com.gte.meterreadingceneco.core.util.MyAppLoader
import com.gte.meterreadingceneco.core.util.NetworkChecker
import com.gte.meterreadingceneco.core.util.TextWatcherListener
import com.gte.meterreadingceneco.databinding.FragmentUpdatePasswordBinding
import com.gte.meterreadingceneco.main_feature.domain.util.ITextListener
import com.gte.meterreadingceneco.main_feature.presentation.viewmodels.user.UserViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

@AndroidEntryPoint
class UpdatePasswordFragment : Fragment(), ITextListener {
    private var param1: String? = null
    private var param2: String? = null

    private val updatePasswordViewModel: UpdatePasswordViewModel by activityViewModels()
    private val userViewModel: UserViewModel by activityViewModels()
    private lateinit var binding: FragmentUpdatePasswordBinding
    private lateinit var appLoader: MyAppLoader
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_update_password, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = FragmentUpdatePasswordBinding.bind(view)
        appLoader = MyAppLoader(requireContext(),resources)
        TextWatcherListener(this).apply {
            binding.txtOldPassword.editText?.addTextChangedListener(/* watcher = */
                this
            )
            binding.txtNewPassword.editText?.addTextChangedListener(/* watcher = */
                this
            )
            binding.txtConfirmPassword.editText?.addTextChangedListener(/* watcher = */
                this
            )
        }

        observeUpdatePasswordApi()

        binding.btnUpdate.setOnClickListener {
            val oldPassword = binding.txtOldPassword.editText?.text.toString()
            val newPassword = binding.txtNewPassword.editText?.text.toString()
            val confirmPassword = binding.txtConfirmPassword.editText?.text.toString()

            val model = UpdatePasswordModel(
                OldPassword = oldPassword,
                NewPassword = newPassword,
                ConfirmPassword = confirmPassword
            )

            val result = updatePasswordViewModel.validateData(model)
            result?.let {
                if(it.isValid) {
                    if(NetworkChecker().isConnectedToNetwork(requireContext())) {
                        lifecycleScope.launch(Dispatchers.IO) {
                            val userData = userViewModel.getUser()
                            userData?.let { u ->
                                lifecycleScope.launch(Dispatchers.Main) {
                                    appLoader.showLoader()
                                }
                                updatePasswordViewModel.updatePassword(u.Token,u.UserId,model)
                            }
                        }
                    }else{
                        Snackbar.make(binding.btnUpdate,"Please check you connection.",Snackbar.LENGTH_LONG).show()
                    }
                }else{
                    binding.tvErrorMessage.text = it.message
                }
            }
        }

        binding.btnCancel.setOnClickListener {
            binding.tvErrorMessage.text = ""
            binding.txtOldPassword.editText?.setText("")
            binding.txtNewPassword.editText?.setText("")
            binding.txtConfirmPassword.editText?.setText("")
        }
    }

    private fun observeUpdatePasswordApi() {
        updatePasswordViewModel.updatePasswordApiState.observe(viewLifecycleOwner) {
            lifecycleScope.launch(Dispatchers.Main) {
                appLoader.dismissLoader()
                binding.tvErrorMessage.text = ""
                binding.txtOldPassword.editText?.setText("")
                binding.txtNewPassword.editText?.setText("")
                binding.txtConfirmPassword.editText?.setText("")
            }

            when(it) {
                is ApiResponse.Success -> {
                    Snackbar.make(binding.btnUpdate,"Successfully updated",Snackbar.LENGTH_LONG).show()
                }

                is ApiResponse.Error -> {
                    Snackbar.make(binding.btnUpdate,"Error: ${it.data?.message}",Snackbar.LENGTH_LONG).show()
                }
                else -> {}
            }
        }
    }

    companion object {

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            UpdatePasswordFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    //TEXT CALLBACK
    override fun onTextResponse(receive: Int) {
        binding.tvErrorMessage.text = ""
    }
}