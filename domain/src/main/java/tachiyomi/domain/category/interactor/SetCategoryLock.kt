package tachiyomi.domain.category.interactor

import dev.zacsweers.metro.Inject
import tachiyomi.domain.category.repository.CategoryRepository
import tachiyomi.domain.library.service.LibraryPreferences

@Inject
class SetCategoryLock(
    private val categoryRepository: CategoryRepository,
    private val libraryPreferences: LibraryPreferences,
) {

    /**
     * Hides or shows a category and stores the digest that unlocks it.
     *
     * @param passwordHash salted hash of the password, or null to remove the password.
     */
    suspend fun await(categoryId: Long, hidden: Boolean, passwordHash: String?) {
        categoryRepository.updateLock(categoryId = categoryId, hidden = hidden, passwordHash = passwordHash)

        if (hidden) {
            // The unseen-updates count is a running total with no per-manga breakdown, so the chapters
            // already counted for this category cannot be subtracted back out. Clear it instead: it is
            // the only way the badge stops showing chapters that the Updates feed will not list.
            libraryPreferences.newUpdatesCount.set(0)
        }
    }
}
