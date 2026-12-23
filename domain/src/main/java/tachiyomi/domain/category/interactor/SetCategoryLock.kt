package tachiyomi.domain.category.interactor

import dev.zacsweers.metro.Inject
import tachiyomi.domain.category.repository.CategoryRepository

@Inject
class SetCategoryLock(
    private val categoryRepository: CategoryRepository,
) {

    /**
     * Hides or shows a category and stores the digest that unlocks it.
     *
     * @param passwordHash salted hash of the password, or null to remove the password.
     */
    suspend fun await(categoryId: Long, hidden: Boolean, passwordHash: String?) {
        categoryRepository.updateLock(categoryId = categoryId, hidden = hidden, passwordHash = passwordHash)
    }
}
