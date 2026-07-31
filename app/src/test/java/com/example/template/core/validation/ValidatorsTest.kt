package com.example.template.core.validation

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ValidatorsTest {

    @Test
    fun validateEmail_empty_returnsError() {
        assertThat(Validators.validateEmail("")).isEqualTo("Email is required")
        assertThat(Validators.validateEmail("   ")).isEqualTo("Email is required")
    }

    @Test
    fun validateEmail_invalid_returnsError() {
        assertThat(Validators.validateEmail("not-an-email")).isEqualTo("Enter a valid email")
        assertThat(Validators.validateEmail("a@b")).isEqualTo("Enter a valid email")
    }

    @Test
    fun validateEmail_valid_returnsNull() {
        assertThat(Validators.validateEmail("eve.holt@reqres.in")).isNull()
    }

    @Test
    fun validatePassword_tooShort_returnsError() {
        assertThat(Validators.validatePassword("12345"))
            .isEqualTo("Password must be at least 6 characters")
    }

    @Test
    fun validatePassword_valid_returnsNull() {
        assertThat(Validators.validatePassword("cityslicka")).isNull()
    }

    @Test
    fun validateName_tooShort_returnsError() {
        assertThat(Validators.validateName("A"))
            .isEqualTo("Name must be at least 2 characters")
    }

    @Test
    fun validateConfirmPassword_mismatch_returnsError() {
        assertThat(Validators.validateConfirmPassword("abcdef", "abcdeg"))
            .isEqualTo("Passwords do not match")
    }

    @Test
    fun validateNoteTitle_empty_returnsError() {
        assertThat(Validators.validateNoteTitle("")).isEqualTo("Title is required")
        assertThat(Validators.validateNoteTitle("  ")).isEqualTo("Title is required")
    }

    @Test
    fun validateNoteTitle_valid_returnsNull() {
        assertThat(Validators.validateNoteTitle("My note")).isNull()
    }
}
