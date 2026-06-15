package ca.runster.data

import java.security.MessageDigest
import java.util.UUID

//handles password hashing with sha256 and random salts
object PasswordHasher {
    private const val SALT_PREFIX = "runster_"
    
    fun hashPassword(password: String, salt: String? = null): String {
        val actualSalt = salt ?: UUID.randomUUID().toString()
        val saltedPassword = "$SALT_PREFIX$actualSalt$password"
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(saltedPassword.toByteArray())
        return hashBytes.joinToString("") { "%02x".format(it) }
    }
    
    // checks if password matches the stored hash
    fun verifyPassword(password: String, hashedPassword: String, salt: String): Boolean {
        val computedHash = hashPassword(password, salt)
        return computedHash == hashedPassword
    }
    
    fun generateSalt(): String {
        return UUID.randomUUID().toString()
    }
}



