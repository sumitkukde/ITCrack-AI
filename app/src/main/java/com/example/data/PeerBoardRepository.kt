package com.example.data

import com.example.model.PeerPrompt
import com.example.model.PeerPromptCategory
import com.example.model.TechDomain

object PeerBoardRepository {

    private val sharedPrompts = listOf(
        PeerPrompt(
            id = "peer_star_1",
            domain = null,
            category = PeerPromptCategory.BEHAVIORAL_STAR,
            title = "Tight Deadline & Conflict Resolution",
            promptText = "Tell me about a time you disagreed with a teammate or stakeholder on a technical approach under a tight deadline. How did you resolve it?",
            peerFollowUp = "Ask: 'What metric or outcome proved your chosen approach worked?'",
            suggestedSeconds = 120
        ),
        PeerPrompt(
            id = "peer_star_2",
            domain = null,
            category = PeerPromptCategory.BEHAVIORAL_STAR,
            title = "Production Bug Ownership",
            promptText = "Describe a bug or failure you caused or discovered late in a project. How did you communicate it and prevent recurrence?",
            peerFollowUp = "Ask: 'What automated check or guardrail did you add afterward?'",
            suggestedSeconds = 120
        ),
        PeerPrompt(
            id = "peer_scen_1",
            domain = null,
            category = PeerPromptCategory.SCENARIO,
            title = "Slow Database Endpoint Triage",
            promptText = "A key dashboard endpoint suddenly jumps from 200ms to 6 seconds after a data growth spike. Walk your peer through your 5-minute debugging checklist.",
            peerFollowUp = "Ask: 'How do you verify whether the bottleneck is query plan, network, or N+1 loops?'",
            suggestedSeconds = 180
        )
    )

    private val domainPrompts = listOf(
        PeerPrompt(
            id = "peer_fe_1",
            domain = TechDomain.FRONTEND,
            category = PeerPromptCategory.DOMAIN_TECH,
            title = "React Re-Render & State Architecture",
            promptText = "A filterable dashboard table lags on every keystroke. Explain how you diagnose wasted React re-renders and split state cleanly.",
            peerFollowUp = "Ask: 'When do React.memo, useMemo, or virtualization actually help vs add overhead?'",
            suggestedSeconds = 150
        ),
        PeerPrompt(
            id = "peer_be_1",
            domain = TechDomain.BACKEND,
            category = PeerPromptCategory.DOMAIN_TECH,
            title = "High-Traffic API Caching & Locking",
            promptText = "Design a ticket booking backend endpoint so two users cannot book the last seat simultaneously under heavy load.",
            peerFollowUp = "Ask: 'Compare optimistic versioning vs database row-level locking.'",
            suggestedSeconds = 150
        ),
        PeerPrompt(
            id = "peer_sf_1",
            domain = TechDomain.SALESFORCE,
            category = PeerPromptCategory.DOMAIN_TECH,
            title = "Flow vs Apex Trigger Decision",
            promptText = "A client asks you to automate complex cross-object Opportunity updates on 50,000 nightly records. Would you choose Record-Triggered Flow, Batch Apex, or Queueable?",
            peerFollowUp = "Ask: 'How do you avoid hitting CPU time or 100 SOQL limits?'",
            suggestedSeconds = 150
        ),
        PeerPrompt(
            id = "peer_sf_2",
            domain = TechDomain.SALESFORCE,
            category = PeerPromptCategory.SCENARIO,
            title = "Sharing Model & OWD Lockout",
            promptText = "Sales reps should see only their own Accounts, EXCEPT regional managers need read/write on high-value accounts > $100k. Design the security layers.",
            peerFollowUp = "Ask: 'Where do Criteria-Based Sharing Rules vs Permission Sets fit?'",
            suggestedSeconds = 150
        ),
        PeerPrompt(
            id = "peer_fs_1",
            domain = TechDomain.FULLSTACK,
            category = PeerPromptCategory.DOMAIN_TECH,
            title = "Auth Session vs JWT Refresh Flow",
            promptText = "Design a secure login & token refresh flow for a React SPA talking to a Node/FastAPI backend. How do you guard against XSS and CSRF?",
            peerFollowUp = "Ask: 'Where should the refresh token be stored—localStorage or HttpOnly cookie?'",
            suggestedSeconds = 180
        ),
        PeerPrompt(
            id = "peer_swe_1",
            domain = TechDomain.CORE_SWE,
            category = PeerPromptCategory.DOMAIN_TECH,
            title = "Design a Rate Limiter",
            promptText = "Walk your peer through designing an API rate limiter (100 req/min per user). Compare Token Bucket vs Sliding Window Counter.",
            peerFollowUp = "Ask: 'How does it stay accurate across 5 backend server instances?'",
            suggestedSeconds = 180
        ),
        PeerPrompt(
            id = "peer_cd_1",
            domain = TechDomain.CLOUD_DEVOPS,
            category = PeerPromptCategory.DOMAIN_TECH,
            title = "Zero-Downtime Kubernetes Rollout",
            promptText = "Explain how you configure RollingUpdate, Readiness Probes, and PodDisruptionBudgets so a bad release never drops live user requests.",
            peerFollowUp = "Ask: 'How do you automate rollback if 5xx error rates spike?'",
            suggestedSeconds = 150
        ),
        PeerPrompt(
            id = "peer_nc_1",
            domain = TechDomain.NETWORKING_CYBER,
            category = PeerPromptCategory.DOMAIN_TECH,
            title = "Secure a Public Web API",
            promptText = "You inherit a legacy REST API exposed to the internet. List the top 4 controls across Network, Transport, Auth, and Input Validation you apply first.",
            peerFollowUp = "Ask: 'How do you mitigate Broken Object Level Authorization (IDOR)?'",
            suggestedSeconds = 150
        ),
        PeerPrompt(
            id = "peer_da_1",
            domain = TechDomain.DATA_AIML,
            category = PeerPromptCategory.DOMAIN_TECH,
            title = "Detect & Fix Data Leakage",
            promptText = "Your ML model scores 0.96 AUC in validation but drops to 0.61 in production. Walk through target leakage, train/test split errors, and drift monitoring.",
            peerFollowUp = "Ask: 'How should scaling/imputation fit inside a Pipeline?'",
            suggestedSeconds = 150
        ),
        PeerPrompt(
            id = "peer_qa_1",
            domain = TechDomain.TESTING_QA,
            category = PeerPromptCategory.DOMAIN_TECH,
            title = "Test Strategy for Payment Checkout",
            promptText = "You have 2 days before release for a new UPI/Card checkout flow. Break down your Functional, Negative, API, and Regression priorities.",
            peerFollowUp = "Ask: 'How do you test idempotency when the user refreshes mid-payment?'",
            suggestedSeconds = 150
        )
    )

    fun getPromptsForDomain(domain: TechDomain): List<PeerPrompt> {
        return domainPrompts.filter { it.domain == domain } + sharedPrompts
    }

    val peerRubricChecklist = listOf(
        "Direct opening thesis in the first 15 seconds",
        "Structured flow (STAR or Problem -> Trade-offs -> Solution)",
        "Mentioned at least 1 concrete edge case or metric",
        "Stayed calm, clear, and within the coordinated timer"
    )
}
