package com.gdgocwidyatama.sukiwalls.data.repository

import com.gdgocwidyatama.sukiwalls.data.model.Contributor
import java.util.Locale

val memberContributor = Contributor(
    name = "Gustyx-Power",
    role = "Member Contributor",
    github = "https://github.com/Gustyx-Power",
    bio = "Part of the SukiWalls community. Built together, one idea at a time.",
    avatarLetter = "G",
    avatarUrl = "https://github.com/Gustyx-Power.png?size=160",
)

val studyJamSpeaker = Contributor(
    name = "Dimas Dwi Ariyanto",
    role = "Speaker On Study Jam Mobile Apps Development GDGoC Widyatama",
    github = "https://github.com/pavelc4",
    bio = "Thank you for the LuminaWalls task prototype that gave SukiWalls its starting point.",
    avatarLetter = "D",
    avatarUrl = "https://github.com/pavelc4.png?size=160",
)

val gdgocTeam = Contributor(
    name = "GDGoC Widyatama Core Team", role = "Organizer & Tech Lead",
    github = "https://github.com/gdgocwidyatama",
    bio = "Google Developer Groups on Campus - Widyatama University.", avatarLetter = "G",
)

fun localContributors(): List<Contributor> = listOf(studyJamSpeaker, gdgocTeam, memberContributor)

internal fun Contributor.identity(): String = github.trim().trimEnd('/').lowercase(Locale.ROOT)
    .removePrefix("https://").removePrefix("http://").removePrefix("www.")
    .ifBlank { name.trim().lowercase(Locale.ROOT) }

fun mergeContributors(local: List<Contributor>, remote: List<Contributor>): List<Contributor> =
    (local + remote).distinctBy { it.identity() }

fun prototypeContributors(remote: List<Contributor>): List<Contributor> =
    mergeContributors(localContributors(), remote).filter {
        it.identity() != memberContributor.identity() && it.identity() != gdgocTeam.identity()
    }
