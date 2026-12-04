package projetseg3502.infrastructure.auth

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.HttpSessionSecurityContextRepository
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.web.bind.annotation.CrossOrigin
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import projetseg3502.domain.membership.Email
import projetseg3502.domain.membership.MembershipFacade

data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val email: String, val role: String, val hikerId: String?)

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = ["http://localhost:4200"], allowCredentials = "true")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val membership: MembershipFacade,
    private val credentialsStore: CredentialsStore,
) {
    private val contextRepo: SecurityContextRepository = HttpSessionSecurityContextRepository()

    @PostMapping("/login")
    fun login(
        @RequestBody body: LoginRequest,
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): ResponseEntity<Any> = try {
        val token = UsernamePasswordAuthenticationToken(body.email.lowercase(), body.password)
        val auth: Authentication = authenticationManager.authenticate(token)
        val context = SecurityContextHolder.createEmptyContext().apply { authentication = auth }
        SecurityContextHolder.setContext(context)
        contextRepo.saveContext(context, request, response)

        val role = auth.authorities.firstOrNull()?.authority?.removePrefix("ROLE_") ?: "HIKER"
        val hikerId = membership.findByEmail(Email(body.email.lowercase()))?.id?.value
        ResponseEntity.ok(LoginResponse(email = body.email.lowercase(), role = role, hikerId = hikerId))
    } catch (ex: BadCredentialsException) {
        ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(mapOf("error" to "Identifiants invalides"))
    }

    @PostMapping("/logout")
    fun logout(request: HttpServletRequest): ResponseEntity<Map<String, String>> {
        request.session.invalidate()
        SecurityContextHolder.clearContext()
        return ResponseEntity.ok(mapOf("status" to "ok"))
    }

    @GetMapping("/me")
    fun me(): ResponseEntity<Any> {
        val auth = SecurityContextHolder.getContext().authentication
        if (auth == null || !auth.isAuthenticated || auth.name == "anonymousUser") {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(mapOf("error" to "Non connecté"))
        }
        val email = auth.name
        val role = auth.authorities.firstOrNull()?.authority?.removePrefix("ROLE_") ?: "HIKER"
        val hikerId = membership.findByEmail(Email(email))?.id?.value
        return ResponseEntity.ok(LoginResponse(email = email, role = role, hikerId = hikerId))
    }
}
