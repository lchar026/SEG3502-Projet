package projetseg3502.infrastructure.persistence.jpa

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import projetseg3502.domain.hikelifecycle.HikeStatus
import projetseg3502.domain.hikelifecycle.RegistrationStatus
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "hikes")
class HikeEntity(
    @Id
    @Column(length = 64)
    var id: String = "",

    @Column(nullable = false, length = 64)
    var organizerId: String = "",

    @Column(nullable = false, length = 64)
    var trailId: String = "",

    @Column(nullable = false, length = 200)
    var title: String = "",

    @Column(nullable = false, length = 2000)
    var description: String = "",

    @Column(nullable = false)
    var startDateTime: LocalDateTime = LocalDateTime.now(),

    @Column(nullable = false)
    var expectedDurationSeconds: Long = 0,

    @Column(nullable = false)
    var registrationDeadline: LocalDate = LocalDate.now(),

    @Column(nullable = false)
    var capacity: Int = 1,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var status: HikeStatus = HikeStatus.OUVERTE,

    @Column(length = 500)
    var cancellationReason: String? = null,

    @OneToMany(
        cascade = [CascadeType.ALL],
        orphanRemoval = true,
        fetch = FetchType.EAGER,
    )
    @JoinColumn(name = "hike_id")
    var registrations: MutableList<RegistrationEntity> = mutableListOf(),
)

@Entity
@Table(name = "registrations")
class RegistrationEntity(
    @Id
    @Column(length = 64)
    var id: String = "",

    @Column(nullable = false, length = 64)
    var hikerId: String = "",

    @Column(nullable = false)
    var signUpDate: LocalDateTime = LocalDateTime.now(),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var status: RegistrationStatus = RegistrationStatus.CONFIRMEE,

    @Column
    var waitlistPosition: Int? = null,
)
