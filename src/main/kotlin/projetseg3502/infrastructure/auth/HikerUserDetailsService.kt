package projetseg3502.infrastructure.auth

import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class HikerUserDetailsService(
    private val credentialsStore: CredentialsStore,
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val creds = credentialsStore.find(username)
            ?: throw UsernameNotFoundException("Utilisateur introuvable : $username")
        return User.builder()
            .username(creds.email)
            .password(creds.passwordHash)
            .authorities(SimpleGrantedAuthority("ROLE_${creds.role}"))
            .build()
    }
}
