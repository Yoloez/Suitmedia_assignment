package com.example.suitmedia_assignment.domain

object PalindromeChecker {
    fun isPalindrome(sentence: String): Boolean {
        val cleaned = sentence.lowercase().filter { it.isLetterOrDigit() }
        if (cleaned.isEmpty()) return false
        return cleaned == cleaned.reversed()
    }
}
