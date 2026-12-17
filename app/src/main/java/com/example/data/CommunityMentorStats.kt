package com.example.data

import com.example.model.PeerSolutionDoc
import com.example.model.PostType
import com.example.model.SituationTag

data class AuthorMentorBadge(
    val authorId: String,
    val authorName: String,
    val totalHelpfulVotes: Long,
    val experiencePosts: Int,
    val badgeTitle: String
)

object CommunityMentorStats {

    fun computeLeaderboard(posts: List<PeerSolutionDoc>, limit: Int = 8): List<AuthorMentorBadge> {
        if (posts.isEmpty()) return emptyList()
        return posts
            .filter { it.authorId.isNotBlank() }
            .groupBy { it.authorId }
            .mapNotNull { (authorId, authorPosts) ->
                val name = authorPosts.firstOrNull()?.authorName?.ifBlank { "Karnataka Student" }
                    ?: return@mapNotNull null
                val totalVotes = authorPosts.sumOf { it.helpfulCount }
                val expCount = authorPosts.count { PostType.fromRaw(it.postType) == PostType.EXPERIENCE }
                val topTag = authorPosts
                    .groupBy { SituationTag.fromRaw(it.situationTag) }
                    .maxByOrNull { it.value.size }
                    ?.key

                val badgeTitle = resolveBadgeTitle(totalVotes, expCount, topTag) ?: return@mapNotNull null
                AuthorMentorBadge(
                    authorId = authorId,
                    authorName = name,
                    totalHelpfulVotes = totalVotes,
                    experiencePosts = expCount,
                    badgeTitle = badgeTitle
                )
            }
            .sortedWith(
                compareByDescending<AuthorMentorBadge> { it.totalHelpfulVotes }
                    .thenByDescending { it.experiencePosts }
            )
            .take(limit)
    }

    fun badgeForAuthor(authorId: String, posts: List<PeerSolutionDoc>): String? {
        if (authorId.isBlank()) return null
        val authorPosts = posts.filter { it.authorId == authorId }
        if (authorPosts.isEmpty()) return null
        val votes = authorPosts.sumOf { it.helpfulCount }
        val expCount = authorPosts.count { PostType.fromRaw(it.postType) == PostType.EXPERIENCE }
        val topTag = authorPosts
            .groupBy { SituationTag.fromRaw(it.situationTag) }
            .maxByOrNull { it.value.size }
            ?.key
        return resolveBadgeTitle(votes, expCount, topTag)
    }

    private fun resolveBadgeTitle(
        totalHelpfulVotes: Long,
        experiencePosts: Int,
        topTag: SituationTag?
    ): String? {
        return when {
            totalHelpfulVotes >= 5 -> "Verified Senior Mentor"
            experiencePosts >= 2 -> when (topTag) {
                SituationTag.RENEWAL_TRAP, SituationTag.MISSED_FIRST_YEAR -> "Renewal Guide"
                SituationTag.LOAN_SUBSIDY, SituationTag.BANK_SEEDING -> "Loan & DBT Mentor"
                else -> "Peer Mentor"
            }
            totalHelpfulVotes >= 1 && experiencePosts >= 1 -> "Helpful Senior"
            else -> null
        }
    }
}
