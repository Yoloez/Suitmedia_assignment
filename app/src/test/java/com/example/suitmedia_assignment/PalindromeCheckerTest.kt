package com.example.suitmedia_assignment

import com.example.suitmedia_assignment.domain.PalindromeChecker
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PalindromeCheckerTest {

    @Test
    fun `prompt examples return expected palindrome results`() {
        assertTrue(PalindromeChecker.isPalindrome("kasur rusak"))
        assertTrue(PalindromeChecker.isPalindrome("step on no pets"))
        assertTrue(PalindromeChecker.isPalindrome("put it up"))
        assertFalse(PalindromeChecker.isPalindrome("suitmedia"))
    }

    @Test
    fun `ignores casing and punctuation`() {
        assertTrue(PalindromeChecker.isPalindrome("Kasur Rusak"))
        assertTrue(PalindromeChecker.isPalindrome("A man, a plan, a canal: Panama"))
        assertTrue(PalindromeChecker.isPalindrome("Madam"))
    }

    @Test
    fun `blank or empty sentence returns false`() {
        assertFalse(PalindromeChecker.isPalindrome(""))
        assertFalse(PalindromeChecker.isPalindrome("   "))
    }
}
