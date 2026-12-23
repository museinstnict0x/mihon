package tachiyomi.domain.category.model

import java.io.Serializable

data class Category(
    val id: Long,
    val name: String,
    val order: Long,
    val flags: Long,
    /** Kept out of every category list until it is unlocked with [passwordHash]. */
    val hidden: Boolean = false,
    /** Salted PBKDF2 digest of the category password, or null when the category has none. */
    val passwordHash: String? = null,
) : Serializable {

    val isSystemCategory: Boolean = id == UNCATEGORIZED_ID

    val isLocked: Boolean = hidden && !passwordHash.isNullOrEmpty()

    companion object {
        const val UNCATEGORIZED_ID = 0L
    }
}
