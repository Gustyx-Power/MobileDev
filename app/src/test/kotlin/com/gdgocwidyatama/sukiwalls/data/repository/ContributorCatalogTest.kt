package com.gdgocwidyatama.sukiwalls.data.repository

import com.gdgocwidyatama.sukiwalls.data.model.Contributor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContributorCatalogTest {
    @Test fun `member credit is available without GitHub`() {
        val member = localContributors().single { it.name == "Gustyx-Power" }
        assertEquals("Member Contributor", member.role)
        assertEquals("https://github.com/Gustyx-Power", member.github)
        assertEquals("G", member.avatarLetter)
        assertEquals(localContributors(), mergeContributors(localContributors(), emptyList()))
    }

    @Test fun `GitHub case and trailing slashes cannot replace the local member role`() {
        val generic = Contributor("gustyx-power", "Open Source Contributor",
            "https://github.com/gustyx-power/", "Remote metadata")
        val merged = mergeContributors(localContributors(), listOf(generic, generic.copy(github = "https://GITHUB.COM/GUSTYX-POWER///")))
        assertEquals(3, merged.size)
        assertEquals("Member Contributor", merged.single { it.name == "Gustyx-Power" }.role)
    }

    @Test fun `remote-only people remain in stable source order without duplicates`() {
        val remote = Contributor("new-person", "Open Source Contributor", "https://github.com/new-person", "")
        val merged = mergeContributors(localContributors(), listOf(remote, remote.copy(github = "https://github.com/NEW-PERSON/")))
        assertEquals(listOf("Dimas Dwi Ariyanto", "GDGoC Widyatama Core Team", "Gustyx-Power", "new-person"), merged.map { it.name })
    }

    @Test fun `speaker and core team keep their local credits over GitHub metadata`() {
        val remoteSpeaker = Contributor("pavelc4", "Open Source Contributor", "http://github.com/PAVELC4/", "")
        val merged = mergeContributors(localContributors(), listOf(remoteSpeaker))
        assertTrue(merged.any { it.name == "Dimas Dwi Ariyanto" &&
            it.role == "Speaker On Study Jam Mobile Apps Development GDGoC Widyatama" &&
            it.github == "https://github.com/pavelc4" })
        assertTrue(merged.any { it.name == "GDGoC Widyatama Core Team" && it.role == "Organizer & Tech Lead" })
        assertEquals(3, merged.size)
    }

    @Test fun `prototype credits group the speaker once and leave team and member to their own sections`() {
        val remote = listOf(
            Contributor("pavelc4", "Open Source Contributor", "https://GITHUB.COM/PAVELC4/", ""),
            Contributor("other-builder", "Open Source Contributor", "https://github.com/other-builder", ""),
            Contributor("GUSTYX-POWER", "Open Source Contributor", "https://github.com/GUSTYX-POWER/", ""),
            Contributor("gdgocwidyatama", "Open Source Contributor", "https://github.com/GDGoCWidyatama/", ""),
        )
        val people = prototypeContributors(remote)
        assertEquals(listOf("Dimas Dwi Ariyanto", "other-builder"), people.map { it.name })
        assertEquals("Speaker On Study Jam Mobile Apps Development GDGoC Widyatama", people.first().role)
        assertEquals("https://github.com/pavelc4", people.first().github)
        assertEquals(listOf("Dimas Dwi Ariyanto"), prototypeContributors(emptyList()).map { it.name })
    }
}
