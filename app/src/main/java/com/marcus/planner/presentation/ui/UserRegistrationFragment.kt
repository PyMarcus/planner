package com.marcus.planner.presentation.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marcus.planner.R
import com.marcus.planner.domain.utils.imageBitmapToBase64
import com.marcus.planner.domain.utils.imageUriToBitmap
import com.marcus.planner.databinding.FragmentUserRegistrationBinding
import com.marcus.planner.presentation.ui.viewmodel.UserRegistrationViewModel
import kotlinx.coroutines.launch


class UserRegistrationFragment : Fragment() {

    private var _binding: FragmentUserRegistrationBinding? = null
    private val binding get() = _binding!!
    private val navController by lazy {findNavController() }

    private val userRegistrationViewModel: UserRegistrationViewModel by activityViewModels()

    // search image of galery
    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()){ uri ->
        if(uri != null){
            binding.ivAddPhoto.setImageURI(uri)
            val imageBitmap = requireContext().imageUriToBitmap(uri)
            imageBitmap?.let { bitmap ->
                val imageBase64 = imageBitmapToBase64(bitmap)
                userRegistrationViewModel.updateProfile(image = imageBase64)
            }
        }else{
            Toast.makeText(requireContext(), "Ops... No one photo has been selected", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserRegistrationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        eventListeners()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setupObservers(){
        lifecycleScope.launch {
            userRegistrationViewModel.isProfileValid.collect { isValid ->
                binding.btnSaveUser.isEnabled = isValid
            }
        }
    }

    private fun eventListeners() {
        with(binding) {

            ivAddPhoto.setOnClickListener {
                pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }

            tietName.addTextChangedListener { text ->
                userRegistrationViewModel.updateProfile(name = text.toString())
            }
            tietEmail.addTextChangedListener { text ->
                userRegistrationViewModel.updateProfile(email = text.toString())
            }
            tietPhone.addTextChangedListener { text ->
                userRegistrationViewModel.updateProfile(phone = text.toString())
            }

            btnSaveUser.setOnClickListener {
                userRegistrationViewModel.saveProfile(onCompleted={
                    navController.navigate(R.id.action_userRegistrationFragment_to_homeFragment)
                })
            }
        }
    }
}