package projetseg3502.infrastructure.auth

import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentHashMap

data class Credentials(
    val email: String,
    val passwordHash: String,
    val role: String,
)

@Component
class CredentialsStore(
    private val encoder: PasswordEncoder,
) {
    private val storage = ConcurrentHashMap<String, Credentials>()

    fun register(email: String, rawPassword: String, role: String) {
        storage[email.lowercase()] = Credentials(
            email = email.lowercase(),
            passwordHash = encoder.encode(rawPassword),
            role = role,
        )
    }

    fun find(email: String): Credentials? = storage[email.lowercase()]
}
