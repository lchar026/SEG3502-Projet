package projetseg3502.infrastructure.persistence.jpa

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface HikeJpaRepository : JpaRepository<HikeEntity, String> {

    @Query(
        """
        select h from HikeEntity h
        join h.registrations r
        where r.id = :registrationId
        """,
    )
    fun findByRegistrationId(registrationId: String): HikeEntity?
}

interface HikerJpaRepository : JpaRepository<HikerEntity, String> {
    fun findByEmail(email: String): HikerEntity?
}

interface InvitationCodeJpaRepository : JpaRepository<InvitationCodeEntity, String>
