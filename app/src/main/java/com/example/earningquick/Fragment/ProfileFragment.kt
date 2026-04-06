package com.example.earningquick.Fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.earningquick.LoginActivity
import com.example.earningquick.R
import com.example.earningquick.databinding.FragmentProfileBinding
import com.example.earningquick.viewmodel.MainViewModel
import com.example.earningquick.viewmodel.UploadStatus
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {
    private val binding: FragmentProfileBinding by lazy{
        FragmentProfileBinding.inflate(layoutInflater)
    }
    private val viewModel: MainViewModel by activityViewModels()

    private val selectImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { viewModel.uploadProfileImage(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe user and coin changes
        viewModel.coins.observe(viewLifecycleOwner) {
            binding.profileCoinCount.text = it.toString()
        }
        viewModel.name.observe(viewLifecycleOwner) {
            binding.profileName.text = it
            binding.detailsName.setText(it)
        }
        viewModel.email.observe(viewLifecycleOwner) {
            binding.detailsEmail.setText(it)
        }
        viewModel.age.observe(viewLifecycleOwner) {
            binding.detailsAge.setText(it)
        }
        viewModel.gender.observe(viewLifecycleOwner) {
            binding.detailsGender.setText(it)
        }

        viewModel.profileImage.observe(viewLifecycleOwner) { imageUrl ->
            if (imageUrl.isNotEmpty()) {
                Glide.with(this).load(imageUrl).into(binding.profileImage)
            }
        }

        viewModel.profileImageUploadStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                UploadStatus.LOADING -> {
                    binding.profileImageProgress.visibility = View.VISIBLE
                    binding.profileImage.visibility = View.INVISIBLE
                }
                UploadStatus.SUCCESS -> {
                    binding.profileImageProgress.visibility = View.GONE
                    binding.profileImage.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), "Profile image uploaded successfully", Toast.LENGTH_SHORT).show()
                    viewModel.resetUploadStatus()
                }
                UploadStatus.ERROR -> {
                    binding.profileImageProgress.visibility = View.GONE
                    binding.profileImage.visibility = View.VISIBLE
                    Toast.makeText(requireContext(), "Profile image upload failed", Toast.LENGTH_SHORT).show()
                    viewModel.resetUploadStatus()
                }
                else -> { // IDLE or null
                    binding.profileImageProgress.visibility = View.GONE
                    binding.profileImage.visibility = View.VISIBLE
                }
            }
        }

        binding.profileImage.setOnClickListener {
            selectImageLauncher.launch("image/*")
        }

        binding.totalCoinsCard.setOnClickListener {
            findNavController().navigate(R.id.action_global_historyFragment)
        }

        binding.personalInfoCard.setOnClickListener {
            // Toggle visibility of the details layout
            if (binding.personalDetailsLayout.isVisible) {
                binding.personalDetailsLayout.visibility = View.GONE
                binding.personalInfoTitle.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_arrow_down, 0)
            } else {
                binding.personalDetailsLayout.visibility = View.VISIBLE
                binding.personalInfoTitle.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_arrow_up, 0)
            }
        }

        binding.editProfileButton.setOnClickListener {
            setFieldsEditable(true)
        }

        binding.saveChangesButton.setOnClickListener {
            setFieldsEditable(false)
            val newName = binding.detailsName.text.toString()
            val newEmail = binding.detailsEmail.text.toString()
            val newAge = binding.detailsAge.text.toString()
            val newGender = binding.detailsGender.text.toString()
            viewModel.setUserDetails(newName, newEmail, newAge, newGender)
        }

        binding.logoutButton.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            startActivity(intent)
            requireActivity().finish()
        }
    }

    private fun setFieldsEditable(isEditable: Boolean) {
        binding.detailsName.isEnabled = isEditable
        binding.detailsEmail.isEnabled = isEditable
        binding.detailsAge.isEnabled = isEditable
        binding.detailsGender.isEnabled = isEditable

        // Update button visibility based on the editable state
        binding.editProfileButton.visibility = if (isEditable) View.GONE else View.VISIBLE
        binding.saveChangesButton.visibility = if (isEditable) View.VISIBLE else View.GONE
    }
}