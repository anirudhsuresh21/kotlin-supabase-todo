package com.example.my_todo_app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.my_todo_app.auth.SupabaseClient
import com.example.my_todo_app.databinding.FragmentSignupBinding
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch

class SignupFragment : Fragment() {

    private var _binding: FragmentSignupBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSignupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSignUp.setOnClickListener {
            performSignUp()
        }

        // Add a login link if you have one
        binding.tvLogin?.setOnClickListener {
            findNavController().navigate(R.id.action_signupFragment_to_loginFragment)
        }
    }

    private fun performSignUp() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword?.text.toString().trim()

        // Basic validation
        if (name.isEmpty()) {
            binding.etName.error = "Name is required"
            return
        }

        if (email.isEmpty()) {
            binding.etEmail.error = "Email is required"
            return
        }

        if (password.isEmpty()) {
            binding.etPassword.error = "Password is required"
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.error = "Please enter a valid email"
            return
        }

        if (password.length < 6) {
            binding.etPassword.error = "Password must be at least 6 characters"
            return
        }

        // Check password confirmation if field exists
        if (confirmPassword.isNotEmpty() && password != confirmPassword) {
            binding.etConfirmPassword?.error = "Passwords do not match"
            return
        }

        // Show loading state
        showLoading(true)

        // Perform signup with Supabase
        lifecycleScope.launch {
            try {
                SupabaseClient.client.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                    // You can add user metadata here
//                    data = mapOf(
//                        "name" to name,
//                        "display_name" to name
//                    )
                }

                // Signup successful
                showLoading(false)
                showToast("Sign up successful! Please check your email to confirm your account.")

                // Navigate back to login
                findNavController().navigate(R.id.action_signupFragment_to_loginFragment)

            } catch (e: Exception) {
                showLoading(false)

                // Handle different types of errors
                val errorMessage = when {
                    e.message?.contains("User already registered") == true ->
                        "An account with this email already exists"
                    e.message?.contains("Invalid email") == true ->
                        "Please enter a valid email address"
                    e.message?.contains("Password should be at least 6 characters") == true ->
                        "Password must be at least 6 characters long"
                    e.message?.contains("signup is disabled") == true ->
                        "New registrations are currently disabled"
                    e.message?.contains("Unable to validate email") == true ->
                        "Please enter a valid email address"
                    else -> "Sign up failed: ${e.message}"
                }

                showToast(errorMessage)
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.btnSignUp.isEnabled = false
            binding.btnSignUp.text = "Creating account..."
            binding.progressBar?.visibility = View.VISIBLE
        } else {
            binding.btnSignUp.isEnabled = true
            binding.btnSignUp.text = "Sign Up"
            binding.progressBar?.visibility = View.GONE
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}