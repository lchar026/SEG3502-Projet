package projetseg3502.domain.hikelifecycle

interface HikeFactory {
    fun create(draft: HikeDraft): Hike
    fun nextRegistrationId(): RegistrationId
}
