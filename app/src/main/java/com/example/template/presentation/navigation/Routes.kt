package com.example.template.presentation.navigation

sealed class Routes(val route: String) {
    data object Splash : Routes("splash")
    data object Login : Routes("login")
    data object Register : Routes("register")
    data object Main : Routes("main")
    data object Dashboard : Routes("dashboard")
    data object NotesList : Routes("notes_list")
    data object NoteEditor : Routes("note_editor?noteId={noteId}") {
        const val ARG_NOTE_ID = "noteId"
        fun create(noteId: Long? = null): String =
            if (noteId == null) "note_editor" else "note_editor?noteId=$noteId"
    }
    data object Profile : Routes("profile")
    data object History : Routes("history")
}
