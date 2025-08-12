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
import com.example.my_todo_app.databinding.FragmentLoginBinding
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_signupFragment)
        }

        binding.btnLogin.setOnClickListener {
            performLogin()
        }

        // Check if user is already logged in
        checkCurrentUser()
    }

    private fun performLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        // Basic validation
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

        // Show loading state
        showLoading(true)

        // Perform login with Supabase
        lifecycleScope.launch {
            try {
                SupabaseClient.client.auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }

                // Login successful
                showLoading(false)
                showToast("Login successful!")

                // Navigate to home fragment
                findNavController().navigate(R.id.action_loginFragment_to_homeFragment)

            } catch (e: Exception) {
                showLoading(false)

                // Handle different types of errors
                val errorMessage = when {
                    e.message?.contains("Invalid login credentials") == true ->
                        "Invalid email or password"
                    e.message?.contains("Email not confirmed") == true ->
                        "Please confirm your email before logging in"
                    e.message?.contains("Too many requests") == true ->
                        "Too many login attempts. Please try again later"
                    else -> "Login failed: ${e.message}"
                }

                showToast(errorMessage)
            }
        }
    }

    private fun checkCurrentUser() {
        lifecycleScope.launch {
            try {
                val currentUser = SupabaseClient.client.auth.currentUserOrNull()
                if (currentUser != null) {
                    // User is already logged in, navigate to home
                    findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                }
            } catch (e: Exception) {
                // Handle error silently or log it
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.btnLogin.isEnabled = false
            binding.btnLogin.text = "Logging in..."
            binding.progressBar?.visibility = View.VISIBLE
        } else {
            binding.btnLogin.isEnabled = true
            binding.btnLogin.text = "Login"
            binding.progressBar?.visibility = View.GONE
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}