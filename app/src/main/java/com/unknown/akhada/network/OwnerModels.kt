package com.unknown.akhada.network

import com.google.gson.annotations.SerializedName

/**
 * Data model for creating a new Gym.
 * Note: Computed fields like pricing_tier, trainer_load, and rating are omitted
 * as they are generated server-side or via Google Places.
 */
data class GymCreate(
    @SerializedName("gym_name") val gymName: String,
    @SerializedName("description") val description: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("contact_number") val contactNumber: String? = null,
    @SerializedName("monthly_fee") val monthlyFee: Int? = null,
    @SerializedName("opening_time") val openingTime: String? = null, // "HH:MM:SS"
    @SerializedName("closing_time") val closingTime: String? = null, // "HH:MM:SS"
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null
)

/**
 * Response for Gym creation.
 */
data class GymCreateResponse(
    @SerializedName("message") val message: String,
    @SerializedName("gym_id") val gymId: Int
)

/**
 * Response for Gym creation/retrieval.
 * Matches the PostgreSQL "gyms" table schema.
 */
data class GymResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("owner_id") val ownerId: Int,
    @SerializedName("gym_name") val gymName: String,
    @SerializedName("description") val description: String,
    @SerializedName("address") val address: String,
    @SerializedName("city") val city: String,
    @SerializedName("contact_number") val contactNumber: String,
    @SerializedName("monthly_fee") val monthlyFee: Int,
    @SerializedName("opening_time") val openingTime: String,
    @SerializedName("closing_time") val closingTime: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("created_at") val createdAt: String
)

/**
 * Gym Dashboard response for Owner Command Center.
 */
data class DashboardResponse(
    @SerializedName("gym_id") val gymId: Int,
    @SerializedName("total_members") val totalMembers: Int,
    @SerializedName("total_trainers") val totalTrainers: Int,
    @SerializedName("membership_plans") val membershipPlans: List<MembershipPlan>,
    @SerializedName("recent_members") val recentMembers: List<RecentMember>
)

data class MembershipPlan(
    @SerializedName("id") val id: Int,
    @SerializedName("plan_name") val planName: String,
    @SerializedName("duration_months") val durationMonths: Int,
    @SerializedName("price") val price: Int,
    @SerializedName("description") val description: String
)

data class RecentMember(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("membership_plan_id") val membershipPlanId: Int,
    @SerializedName("plan_name") val planName: String,
    @SerializedName("status") val status: String, // "active" | "cancelled"
    @SerializedName("joined_at") val joinedAt: String
)

/**
 * Data model for creating a trainer.
 */
data class TrainerCreate(
    @SerializedName("gym_id") val gymId: Int,
    @SerializedName("trainer_name") val trainerName: String,
    @SerializedName("specialization") val specialization: String,
    @SerializedName("contact_number") val contactNumber: String,
    @SerializedName("experience_years") val experienceYears: Int
)

/**
 * Response for trainer creation.
 */
data class TrainerResponse(
    @SerializedName("message") val message: String,
    @SerializedName("trainer_id") val trainerId: Int
)

/**
 * Trainer row returned from GET /trainers/
 */
data class TrainerListItem(
    @SerializedName("id") val id: Int,
    @SerializedName("gym_id") val gymId: Int,
    @SerializedName("trainer_name") val trainerName: String,
    @SerializedName("specialization") val specialization: String,
    @SerializedName("contact_number") val contactNumber: String,
    @SerializedName("experience_years") val experienceYears: Int,
    @SerializedName("created_at") val createdAt: String
)

/**
 * Assign a member to a trainer.
 */
data class TrainerAssignmentCreate(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("trainer_id") val trainerId: Int,
    @SerializedName("gym_id") val gymId: Int
)

/**
 * Reward item from GET /rewards/my
 */
data class RewardItem(
    @SerializedName("id") val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("points") val points: Int,
    @SerializedName("reason") val reason: String,
    @SerializedName("created_at") val createdAt: String
)

/**
 * User membership purchase request (Joining a Gym).
 * Aligned with user_memberships table requirements.
 */
data class UserMembershipPurchaseRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("gym_id") val gymId: Int,
    @SerializedName("start_date") val startDate: String, // "YYYY-MM-DD"
    @SerializedName("end_date") val endDate: String,     // "YYYY-MM-DD"
    @SerializedName("status") val status: String = "active"
)

/**
 * User membership purchase response.
 */
data class UserMembershipPurchaseResponse(
    @SerializedName("message") val message: String,
    @SerializedName("user_membership_id") val userMembershipId: Int
)