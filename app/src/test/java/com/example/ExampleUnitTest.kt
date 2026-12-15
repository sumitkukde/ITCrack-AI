package com.example

import com.example.data.CurriculumRepository
import com.example.data.PeerBoardRepository
import com.example.data.TechBankRepository
import com.example.model.CompanyTrack
import com.example.model.RoadmapTimeline
import com.example.model.TechDomain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun allNineDomainsHaveRoadmapsFlashcardsChallengesAndPeerPrompts() {
        assertEquals(9, TechDomain.entries.size)

        for (domain in TechDomain.entries) {
            val roadmap = CurriculumRepository.buildRoadmap(
                domain = domain,
                timeline = RoadmapTimeline.PLAN_15,
                companyTrack = CompanyTrack.CONSULTING_BIG4
            )
            assertEquals("Roadmap should have 6 milestones for $domain", 6, roadmap.size)

            val explainers = CurriculumRepository.getExplainerConcepts(domain)
            assertTrue("Explainers missing for $domain", explainers.size >= 4)

            val flashcards = TechBankRepository.getFlashcardsForDomain(domain)
            assertTrue("Flashcards missing for $domain", flashcards.size >= 6)

            val quizzes = TechBankRepository.getQuizForDomain(domain)
            assertTrue("Scenario quizzes missing for $domain", quizzes.size >= 2)

            val challenges = TechBankRepository.getChallengesForDomain(domain)
            assertTrue("Coding challenges missing for $domain", challenges.size >= 5)

            val peerPrompts = PeerBoardRepository.getPromptsForDomain(domain)
            assertTrue("Peer prompts missing for $domain", peerPrompts.size >= 4)
        }
    }

    @Test
    fun aptitudeAndVerbalBanksCoverExpectedTopics() {
        assertTrue(CurriculumRepository.verbalQuestions.size >= 4)
        assertTrue(CurriculumRepository.aptitudeQuestions.size >= 8)
    }
}
