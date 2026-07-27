package com.unknown.akhada

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.unknown.akhada.data.SessionManager
import com.unknown.akhada.network.RetrofitClient
import com.unknown.akhada.network.UserLoginRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

class LoginActivity : AppCompatActivity() {
    
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        
        // Initialize network client with application context for JWT injection
        RetrofitClient.init(applicationContext)
        
        sessionManager = SessionManager(this)
        
        if (savedInstanceState == null) {
            replaceFragment(AuthEntryFragment())
        }
    }

    fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .setCustomAnimations(
                android.R.anim.slide_in_left,
                android.R.anim.slide_out_right,
                android.R.anim.slide_in_left,
                android.R.anim.slide_out_right,
            )
            .replace(R.id.auth_fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    /**
     * Dispatches an asynchronous Login request to the FastAPI backend.
     * Updates: Accepts Name, Email, and Password to match the backend UserLogin Pydantic schema.
     */
    fun performLogin(name: String, email: String, pass: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Step 1: Payload Assembly (JSON Body Matching Pydantic)
                val request = UserLoginRequest(fullName = name, email = email, password = pass)
                val response = RetrofitClient.apiService.loginUser(request)

                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && (response.body() != null)) {
                        val loginData = response.body()!!
                        
                        // Step 2: Session Caching
                        sessionManager.saveLoginSession(email, loginData.accessToken)
                        
                        // For demo purposes, we infer role or fetch from profile
                        val inferredRole = sessionManager.getUserRole() ?: SessionManager.ROLE_MEMBER
                        
                        if (inferredRole == SessionManager.ROLE_OWNER && sessionManager.getGymId() == null) {
                            replaceFragment(OwnerOnboardingFragment())
                        } else {
                            completeOnboarding(inferredRole)
                        }
                        
                        Toast.makeText(this@LoginActivity, "Authentication Successful", Toast.LENGTH_SHORT).show()
                    } else {
                        // Catch HTTP 422 (Validation Rejection) or 401
                        val errorMsg = when (response.code()) {
                            401 -> "Invalid Credentials"
                            422 -> "Validation Error: Verify Name, Email and Password"
                            429 -> "Rate Limit Exceeded. Try again later."
                            else -> "Server Handshake Failure: ${response.code()}"
                        }
                        Toast.makeText(this@LoginActivity, errorMsg, Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: IOException) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "Gateway Timeout. Check local Wi-Fi.${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "Critical Connection Failure ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    fun completeOnboarding(role: String) {
        sessionManager.setUserRole(role)
        sessionManager.setOnboardingComplete(true)
        
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
