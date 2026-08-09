package com.example.data

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val wallet_coins: Double = 0.0,
    val win_coins: Double = 0.0,
    val matches_played: Int = 0,
    val total_kills: Int = 0,
    val amount_won: Double = 0.0,
    val push_token: String = ""
)

data class Match(
    val match_id: String = "",
    val title: String = "",
    val category: String = "TOURNAMENT", // "TOURNAMENT" | "SOLO"
    val match_type: String = "FULL MAP",
    val date_time: String = "",
    val prize_pool: Double = 0.0,
    val per_kill: Double = 0.0,
    val entry_fee: Double = 0.0,
    val joined_count: Int = 0,
    val max_slots: Int = 48,
    val map_name: String = "BERMUDA",
    val version: String = "TPP",
    val status: String = "UPCOMING", // "UPCOMING" | "ONGOING" | "COMPLETED"
    val room_id: String = "",
    val room_pass: String = "",
    val rules_text: String = "Screen recording is mandatory. Matches will be canceled if hackers are found."
)

data class Participant(
    val user_id: String = "",
    val ign_name: String = "",
    val slot_number: Int = 0,
    val joined_at: Timestamp? = null
)

data class Transaction(
    val transaction_id: String = "",
    val user_id: String = "",
    val type: String = "ADD", // "ADD" | "WITHDRAW"
    val amount: Double = 0.0,
    val payout_method: String = "UPI",
    val upi_id: String? = null,
    val status: String = "PENDING", // "PENDING" | "SUCCESS" | "REJECTED"
    val timestamp: Timestamp? = null
)
