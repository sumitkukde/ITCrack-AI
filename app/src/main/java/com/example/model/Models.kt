package com.example.model

enum class TechDomain(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val keySkills: List<String>
) {
    FRONTEND(
        id = "frontend",
        title = "Frontend Developer",
        shortTitle = "Frontend",
        subtitle = "HTML5, CSS3, JavaScript ES6+, React, TypeScript & Web Perf",
        keySkills = listOf("React Hooks", "CSS Grid & Flexbox", "TypeScript", "Core Web Vitals", "Accessibility", "State Mgmt")
    ),
    BACKEND(
        id = "backend",
        title = "Backend Developer",
        shortTitle = "Backend",
        subtitle = "Node.js, Python/FastAPI, Java Spring, SQL/Redis & Microservices",
        keySkills = listOf("REST & GraphQL", "Auth & JWT", "SQL Indexing", "Redis Caching", "Queues & Async", "Rate Limiting")
    ),
    SALESFORCE(
        id = "salesforce",
        title = "Salesforce & CRM",
        shortTitle = "Salesforce",
        subtitle = "Admin, Apex, LWC, SOQL, Flows, Triggers & Governor Limits",
        keySkills = listOf("Apex Triggers", "SOQL & SOSL", "LWC", "Flows", "Governor Limits", "Sharing Rules")
    ),
    FULLSTACK(
        id = "fullstack",
        title = "Full-Stack Web Dev",
        shortTitle = "Full-Stack",
        subtitle = "React, Node.js, FastAPI/Django, REST APIs & Deployment",
        keySkills = listOf("React Hooks", "Node & Express", "REST & JWT", "FastAPI", "Event Loop", "CORS & Caching")
    ),
    CORE_SWE(
        id = "core_swe",
        title = "Software Development",
        shortTitle = "Software Dev",
        subtitle = "Java, Python, C++, OOPS, DSA & System Design Basics",
        keySkills = listOf("OOPS & SOLID", "Arrays & Trees", "Java JVM / Python", "Concurrency", "Load Balancing", "Design Patterns")
    ),
    CLOUD_DEVOPS(
        id = "cloud_devops",
        title = "Cloud & DevOps",
        shortTitle = "Cloud/DevOps",
        subtitle = "AWS, Azure, GCP, Docker, Kubernetes, CI/CD & Linux",
        keySkills = listOf("Docker Containers", "Kubernetes Pods", "CI/CD Pipelines", "AWS IAM & VPC", "Terraform", "Linux Shell")
    ),
    NETWORKING_CYBER(
        id = "networking_cyber",
        title = "Cybersecurity & Net",
        shortTitle = "Cybersecurity",
        subtitle = "OSI Model, TCP/IP, DNS, Firewalls, VPNs, CIA Triad & OWASP",
        keySkills = listOf("OSI 7 Layers", "TCP vs UDP", "Subnetting & DNS", "OWASP Top 10", "TLS & VPNs", "IAM & Zero Trust")
    ),
    DATA_AIML(
        id = "data_aiml",
        title = "Data Science & AI/ML",
        shortTitle = "Data & AI",
        subtitle = "SQL, MySQL, MongoDB, Python ML, NLP & Power BI",
        keySkills = listOf("SQL Window Funcs", "Overfitting & Bias", "NoSQL vs SQL", "Transformers/NLP", "Feature Eng.", "Power BI DAX")
    ),
    TESTING_QA(
        id = "testing_qa",
        title = "Software Testing & QA",
        shortTitle = "QA & Testing",
        subtitle = "Manual Testing, Selenium, API Testing, SDLC/STLC & Agile",
        keySkills = listOf("SDLC vs STLC", "Selenium WebDriver", "Postman / REST QA", "Regression Suite", "Test Pyramid", "Jira & Agile")
    )
}

enum class RoadmapTimeline(val id: String, val label: String, val days: Int) {
    SPRINT_5("5_day", "5-Day Sprint", 5),
    PLAN_15("15_day", "15-Day Plan", 15),
    MASTERY_30("30_day", "30-Day Mastery", 30)
}

enum class CompanyTrack(val id: String, val label: String, val focusNote: String) {
    SERVICE_MASS("service", "Service / Mass Recruiter", "TCS, Infosys, Wipro, Accenture, Cognizant, Capgemini"),
    CONSULTING_BIG4("consulting", "Consulting / Big 4", "Deloitte, PwC, EY, KPMG & Salesforce SI Partners"),
    PRODUCT_STARTUP("product", "Product Startup", "High-bar DSA, architecture, live coding & ownership")
}

data class RoadmapTask(
    val id: String,
    val dayLabel: String,
    val title: String,
    val detail: String,
    val roundTag: String
)

data class VerbalQuestion(
    val id: String,
    val category: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

enum class AptitudeTopic(val label: String) {
    ALL("All Topics"),
    PERCENTAGES("Percentages"),
    PROFIT_LOSS("Profit & Loss"),
    TIME_WORK("Time & Work"),
    PROBABILITY("Probability"),
    NUMBER_SERIES("Number Series"),
    SYLLOGISMS("Syllogisms"),
    DATA_INTERPRETATION("Data Interpretation")
}

data class AptitudeQuestion(
    val id: String,
    val topic: AptitudeTopic,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val shortcutExplanation: String
)

data class Flashcard(
    val id: String,
    val domain: TechDomain?,
    val category: String,
    val frontQuestion: String,
    val backAnswer: String,
    val interviewTip: String
)

data class TechQuizQuestion(
    val id: String,
    val domain: TechDomain?,
    val category: String,
    val scenario: String,
    val options: List<String>,
    val correctIndex: Int,
    val rationale: String
)

enum class ChallengeCategory(val label: String) {
    DSA("DSA Logic"),
    SQL("SQL Queries"),
    DOMAIN("Domain Snippet")
}

data class CodingChallenge(
    val id: String,
    val domain: TechDomain?,
    val category: ChallengeCategory,
    val difficulty: String,
    val title: String,
    val problemStatement: String,
    val starterCode: String,
    val referenceSolution: String,
    val complexityNote: String
)

enum class MockPersona(val label: String, val subtitle: String, val systemRole: String) {
    TECH_PANEL(
        label = "Domain Technical Panel",
        subtitle = "Deep architecture, scenarios & follow-up probing",
        systemRole = "Senior Technical Architect conducting a structured technical round"
    ),
    CONSULTING_STAR(
        label = "Consulting / STAR Round",
        subtitle = "Deloitte/Big 4 client scenarios, impact & leadership",
        systemRole = "Consulting Manager evaluating client-readiness and STAR behavioral depth"
    ),
    HR_ROUND(
        label = "HR & Culture Fit",
        subtitle = "Career goals, relocation, teamwork & salary expectations",
        systemRole = "Lead HR Talent Partner assessing communication, adaptability, and culture fit"
    )
}

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestampLabel: String = ""
)

data class ReadinessScorecard(
    val overallScore: Int,
    val technicalDepth: Int,
    val communicationScore: Int,
    val problemSolvingScore: Int,
    val verdict: String,
    val strengths: List<String>,
    val improvements: List<String>,
    val nextAction: String,
    val domainLabel: String = "",
    val personaLabel: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)

enum class PeerSessionFormat(val label: String, val durationMinutes: Int) {
    ONE_ON_ONE("1:1 Peer Swap", 30),
    SPEED_DRILL("15m Speed Drill", 15),
    PANEL_BOARD("Group Panel (3x)", 45)
}

enum class PeerPromptCategory(val label: String) {
    ALL("All"),
    DOMAIN_TECH("Domain Tech"),
    BEHAVIORAL_STAR("Behavioral STAR"),
    SCENARIO("Live Scenario")
}

data class PeerPrompt(
    val id: String,
    val domain: TechDomain?,
    val category: PeerPromptCategory,
    val title: String,
    val promptText: String,
    val peerFollowUp: String,
    val suggestedSeconds: Int
)

data class PeerSession(
    val id: String,
    val partnerName: String,
    val domainTitle: String,
    val formatLabel: String,
    val slotLabel: String,
    val roleLabel: String,
    val isCompleted: Boolean = false
)

enum class AiProviderMode(val label: String, val subtitle: String) {
    FIREBASE_GEMINI("Firebase Gemini AI (Built-in)", "Zero API key required via Firebase AI Logic"),
    BYOK_GEMINI("BYOK: Google Gemini API", "Direct browser/device key via Google AI endpoint"),
    BYOK_OPENAI("BYOK: OpenAI API", "Direct gpt-4o-mini endpoint with your own key"),
    BYOK_CLAUDE("BYOK: Anthropic Claude API", "Direct Claude Haiku/Sonnet endpoint with your own key"),
    OFFLINE_SAMPLE("Offline Practice Mode", "Instant built-in sample feedback without network calls")
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}
