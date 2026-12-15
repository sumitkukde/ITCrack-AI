package com.example.data

import com.example.model.AptitudeQuestion
import com.example.model.AptitudeTopic
import com.example.model.CompanyTrack
import com.example.model.RoadmapTask
import com.example.model.RoadmapTimeline
import com.example.model.TechDomain
import com.example.model.VerbalQuestion

object CurriculumRepository {

    fun buildRoadmap(
        domain: TechDomain,
        timeline: RoadmapTimeline,
        companyTrack: CompanyTrack
    ): List<RoadmapTask> {
        val companyAccent = when (companyTrack) {
            CompanyTrack.SERVICE_MASS -> "Mass-Recruiter Aptitude & Core CS Polish"
            CompanyTrack.CONSULTING_BIG4 -> "Client Case Framing & Behavioral STAR"
            CompanyTrack.PRODUCT_STARTUP -> "High-Bar Coding & Architecture Depth"
        }
        val skills = domain.keySkills
        val dayScale = when (timeline) {
            RoadmapTimeline.SPRINT_5 -> listOf("Day 1", "Day 2", "Day 3", "Day 4", "Day 5", "Day 5 Eve")
            RoadmapTimeline.PLAN_15 -> listOf("Days 1-2", "Days 3-5", "Days 6-8", "Days 9-11", "Days 12-13", "Days 14-15")
            RoadmapTimeline.MASTERY_30 -> listOf("Days 1-5", "Days 6-10", "Days 11-16", "Days 17-22", "Days 23-26", "Days 27-30")
        }

        return listOf(
            RoadmapTask(
                id = "${domain.id}_${timeline.id}_${companyTrack.id}_1",
                dayLabel = dayScale[0],
                title = "Verbal Pitch & ${domain.shortTitle} Vocabulary",
                detail = "Record a 60s elevator pitch tailored for ${companyTrack.label} and master 4-sentence explanations for ${skills.getOrElse(0) { domain.shortTitle }}.",
                roundTag = "Round 1"
            ),
            RoadmapTask(
                id = "${domain.id}_${timeline.id}_${companyTrack.id}_2",
                dayLabel = dayScale[1],
                title = "Timed Aptitude Speed Drills",
                detail = "Solve 20 mixed Quantitative & Logical questions (Percentages, Time & Work, Syllogisms, DI) targeting <60s per question.",
                roundTag = "Round 2"
            ),
            RoadmapTask(
                id = "${domain.id}_${timeline.id}_${companyTrack.id}_3",
                dayLabel = dayScale[2],
                title = "Core CS Foundations: OOPS, DBMS & Networks",
                detail = "Review 15 Core CS flashcards covering ACID properties, normalization, TCP/UDP, and SOLID principles.",
                roundTag = "Round 3"
            ),
            RoadmapTask(
                id = "${domain.id}_${timeline.id}_${companyTrack.id}_4",
                dayLabel = dayScale[3],
                title = "${domain.shortTitle} Deep Dive: ${skills.take(3).joinToString(", ")}",
                detail = "Complete scenario quizzes and ask the Beginner AI Tutor to clarify edge cases in ${skills.getOrElse(1) { "core workflows" }} & ${skills.getOrElse(2) { "architecture" }}.",
                roundTag = "Round 3"
            ),
            RoadmapTask(
                id = "${domain.id}_${timeline.id}_${companyTrack.id}_5",
                dayLabel = dayScale[4],
                title = "Coding & Query Sandbox + Big-O Review",
                detail = "Write and AI-review 2 DSA problems, 2 SQL Joins/Window queries, and 1 ${domain.shortTitle} implementation snippet.",
                roundTag = "Round 4"
            ),
            RoadmapTask(
                id = "${domain.id}_${timeline.id}_${companyTrack.id}_6",
                dayLabel = dayScale[5],
                title = "Full Mock Panel: $companyAccent",
                detail = "Paste your resume and complete a 5-turn AI Mock Interview to generate your Readiness Scorecard (>75% target).",
                roundTag = "Round 5"
            )
        )
    }

    fun getExplainerConcepts(domain: TechDomain): List<Pair<String, String>> = when (domain) {
        TechDomain.FRONTEND -> listOf(
            "React Virtual DOM & Key Reconciliation" to "Explain how React batches state changes, diffs trees efficiently, and uses stable keys so list items keep state.",
            "CSS Flexbox vs CSS Grid" to "Clarify when 1-dimensional axis alignment (Flexbox) beats 2-dimensional track layouts (Grid) in responsive UI.",
            "Browser Rendering & Core Web Vitals" to "Explain LCP, INP, and CLS plus how code splitting and lazy images boost page load speed.",
            "Closures & Event Delegation in JS" to "Show how lexical closures preserve private state and event bubbling keeps large lists fast."
        )
        TechDomain.BACKEND -> listOf(
            "REST API Idempotency & Status Codes" to "Explain PUT vs POST, Idempotency-Key retries for payments, and exact usage of 200, 201, 400, 401, and 409.",
            "SQL Indexing & Query Execution Plans" to "Explain how B-Tree indexes speed WHERE/JOIN lookups while slowing bulk writes.",
            "Redis Caching Strategies (Cache-Aside)" to "Walk through cache hits, misses, TTL expiration, and cache stampede prevention.",
            "Rate Limiting & Message Queues" to "Explain Token Bucket rate limits and why heavy tasks belong in async worker queues (Kafka/RabbitMQ)."
        )
        TechDomain.SALESFORCE -> listOf(
            "Salesforce Governor Limits" to "Explain why Salesforce enforces per-transaction execution limits (like 100 SOQL queries) in a multi-tenant cloud and how bulkification prevents hitting them.",
            "Trigger.new vs Trigger.old" to "Describe how Trigger context variables track before/after record states and when to use Before vs After triggers.",
            "SOQL vs SOSL" to "Compare structured object queries (SOQL) against cross-object text search (SOSL) with a practical CRM example.",
            "LWC Reactive Properties (@wire & @track)" to "Explain how Lightning Web Components fetch data declaratively and update the DOM efficiently."
        )
        TechDomain.FULLSTACK -> listOf(
            "REST API Idempotency & Status Codes" to "Explain the difference between PUT and POST, and when a backend should return 200, 201, 400, 401, or 409.",
            "JavaScript Event Loop & Microtasks" to "Clarify how the call stack, microtask queue (Promises), and macrotask queue (setTimeout) execute asynchronously.",
            "React Virtual DOM & Reconciliation" to "Explain how React batches state updates and uses keys to diff trees efficiently.",
            "JWT Authentication vs Sessions" to "Compare stateless signed tokens against server-side session stores, including XSS/CSRF trade-offs."
        )
        TechDomain.CORE_SWE -> listOf(
            "Polymorphism vs Encapsulation" to "Explain how runtime method overriding enables extensible architecture while encapsulation protects invariants.",
            "HashMap Internal Working & Collisions" to "Describe hashing, bucket indexing, load factor resizing, and O(1) average vs O(n)/O(log n) worst-case lookups.",
            "Process vs Thread & Deadlocks" to "Distinguish isolated memory spaces from shared-memory threads and name the four Coffman conditions for deadlock.",
            "Horizontal vs Vertical Scaling" to "Explain when to scale up hardware vs distribute load across stateless servers behind a load balancer."
        )
        TechDomain.CLOUD_DEVOPS -> listOf(
            "Docker Container vs Virtual Machine" to "Explain why containers share the host OS kernel for millisecond startup while VMs virtualize full guest OS kernels.",
            "CI/CD Pipeline Stages" to "Walk through commit triggers, automated unit/integration tests, artifact builds, and zero-downtime blue-green deployment.",
            "Kubernetes Pod, Deployment & Service" to "Describe how Deployments maintain desired Pod replicas and how Services provide stable DNS/load balancing.",
            "AWS IAM Least Privilege & VPC Subnets" to "Explain public vs private subnets with NAT gateways and why IAM roles beat long-lived access keys."
        )
        TechDomain.NETWORKING_CYBER -> listOf(
            "OSI 7-Layer Model & TCP 3-Way Handshake" to "Walk through SYN, SYN-ACK, ACK and explain how Transport (L4) differs from Network (L3).",
            "Subnetting & CIDR (/24 vs /26)" to "Explain how subnet masks split network vs host bits and why organizations segment VLANs.",
            "CIA Triad & Defense in Depth" to "Define Confidentiality, Integrity, and Availability with a real-world enterprise control for each.",
            "OWASP Top 10: SQL Injection vs XSS" to "Contrast parameterized queries preventing SQLi against output encoding and CSP preventing XSS."
        )
        TechDomain.DATA_AIML -> listOf(
            "Overfitting vs Underfitting (Bias-Variance)" to "Explain how excessive model complexity memorizes noise and how regularization or cross-validation fixes it.",
            "SQL INNER JOIN vs LEFT JOIN vs Window Functions" to "Clarify row preservation in outer joins and how RANK()/ROW_NUMBER() preserve detail rows unlike GROUP BY.",
            "SQL vs NoSQL (CAP Theorem)" to "Compare ACID relational schemas with horizontally scalable document stores for high-velocity unstructured data.",
            "Precision vs Recall & F1 Score" to "Explain when minimizing false positives (Precision) matters more than minimizing false negatives (Recall)."
        )
        TechDomain.TESTING_QA -> listOf(
            "SDLC vs STLC & Shift-Left Testing" to "Explain how testing activities run parallel to development early to catch defects cheaply.",
            "Smoke vs Sanity vs Regression Testing" to "Distinguish build-stability checks, targeted bug-fix verification, and full suite safety nets.",
            "API Testing & Contract Validation" to "Explain verifying status codes, JSON schemas, auth headers, and negative edge cases in Postman/REST Assured.",
            "Explicit Wait vs Implicit Wait in Selenium" to "Explain why polling for specific DOM conditions with WebDriverWait prevents flaky UI tests."
        )
    }

    val verbalQuestions: List<VerbalQuestion> = listOf(
        VerbalQuestion(
            id = "v1",
            category = "Grammar & Agreement",
            prompt = "Neither the senior architect nor the two backend developers ___ ready for the production cutover.",
            options = listOf("is", "are", "was", "has been"),
            correctIndex = 1,
            explanation = "With 'neither...nor', the verb agrees with the nearest subject ('the two backend developers' = plural -> 'are')."
        ),
        VerbalQuestion(
            id = "v2",
            category = "Corporate Precision",
            prompt = "Choose the most professional way to report a 2-day sprint delay to a client stakeholder:",
            options = listOf(
                "Hey, the API broke so we will be late by 2 days.",
                "Due to an unexpected third-party sandbox outage, delivery shifts from Wednesday to Friday; mitigation is underway.",
                "We cannot finish on time because testing took too long.",
                "Sorry for the delay, hopefully we can deploy next week."
            ),
            correctIndex = 1,
            explanation = "Strong client communication states the root cause objectively, gives a concrete revised date, and highlights active mitigation."
        ),
        VerbalQuestion(
            id = "v3",
            category = "Sentence Correction",
            prompt = "Had the team ___ the load test earlier, the memory leak would have been caught before release.",
            options = listOf("ran", "run", "running", "runs"),
            correctIndex = 1,
            explanation = "Third conditional inverted structure ('Had + subject + past participle') requires 'run' (past participle of run)."
        ),
        VerbalQuestion(
            id = "v4",
            category = "Active Clarity",
            prompt = "Which sentence is clearest for a project resume bullet?",
            options = listOf(
                "Optimization of database queries was done by me for faster loading.",
                "Reduced API p95 latency by 42% by indexing composite SQL columns and caching hot reads in Redis.",
                "Worked on improving backend speed and database performance in the project.",
                "Was responsible for SQL queries and Redis cache management."
            ),
            correctIndex = 1,
            explanation = "Action verb + measurable metric (42%) + specific technical mechanism makes impact immediately scannable."
        )
    )

    val aptitudeQuestions: List<AptitudeQuestion> = listOf(
        AptitudeQuestion(
            id = "a1",
            topic = AptitudeTopic.PERCENTAGES,
            question = "A cloud server bill increases by 20% in Q1 and then decreases by 20% in Q2. What is the net percentage change from the original bill?",
            options = listOf("0% change", "4% decrease", "4% increase", "2% decrease"),
            correctIndex = 1,
            shortcutExplanation = "Successive change formula: a + b + (ab)/100 = +20 - 20 + (20 * -20)/100 = -4% (4% decrease)."
        ),
        AptitudeQuestion(
            id = "a2",
            topic = AptitudeTopic.PERCENTAGES,
            question = "In a campus drive, 65% cleared Aptitude, 55% cleared Coding, and 30% cleared both. What percentage failed both rounds?",
            options = listOf("10%", "15%", "20%", "5%"),
            correctIndex = 0,
            shortcutExplanation = "Cleared at least one = 65 + 55 - 30 = 90%. Therefore failed both = 100% - 90% = 10%."
        ),
        AptitudeQuestion(
            id = "a3",
            topic = AptitudeTopic.PROFIT_LOSS,
            question = "An IT vendor sells a laptop for $990 at a 10% profit. What would be the selling price to earn a 20% profit?",
            options = listOf("$1,080", "$1,100", "$1,050", "$1,120"),
            correctIndex = 0,
            shortcutExplanation = "110% of Cost Price = 990 -> Cost Price = 900. For 20% profit: 900 * 1.20 = $1,080."
        ),
        AptitudeQuestion(
            id = "a4",
            topic = AptitudeTopic.TIME_WORK,
            question = "Developer A completes a module in 12 days and Developer B in 18 days. They work together for 4 days, then A leaves. How many more days will B take to finish?",
            options = listOf("6 days", "8 days", "10 days", "5 days"),
            correctIndex = 1,
            shortcutExplanation = "LCM(12,18)=36 units. A=3 u/day, B=2 u/day. In 4 days together: 4*(3+2)=20 units. Remaining=16 units. B alone: 16/2 = 8 days."
        ),
        AptitudeQuestion(
            id = "a5",
            topic = AptitudeTopic.PROBABILITY,
            question = "Two fair dice are rolled simultaneously. What is the probability that the sum of the numbers is at least 10?",
            options = listOf("1/6", "1/12", "5/36", "1/9"),
            correctIndex = 0,
            shortcutExplanation = "Favorable outcomes for sum >= 10: (4,6),(5,5),(6,4),(5,6),(6,5),(6,6) = 6 outcomes. Total = 36. 6/36 = 1/6."
        ),
        AptitudeQuestion(
            id = "a6",
            topic = AptitudeTopic.NUMBER_SERIES,
            question = "Find the missing term in the series: 7, 15, 32, 67, 138, ?",
            options = listOf("279", "281", "275", "284"),
            correctIndex = 1,
            shortcutExplanation = "Pattern: *2 + 1, *2 + 2, *2 + 3, *2 + 4, *2 + 5. So 138 * 2 + 5 = 276 + 5 = 281."
        ),
        AptitudeQuestion(
            id = "a7",
            topic = AptitudeTopic.SYLLOGISMS,
            question = "Statements: All APIs are Endpoints. Some Endpoints are Secure. Conclusions: I. Some APIs are Secure. II. All Secure are Endpoints.",
            options = listOf(
                "Only Conclusion I follows",
                "Only Conclusion II follows",
                "Both I and II follow",
                "Neither I nor II follows"
            ),
            correctIndex = 3,
            shortcutExplanation = "APIs sit inside Endpoints, and Secure overlaps Endpoints—but Secure need not overlap APIs or stay fully inside Endpoints. Neither follows."
        ),
        AptitudeQuestion(
            id = "a8",
            topic = AptitudeTopic.DATA_INTERPRETATION,
            question = "Q1–Q4 Cloud Incidents: Q1=120, Q2=90, Q3=60, Q4=45. What is the percentage reduction in incidents from Q1 to Q4?",
            options = listOf("62.5%", "60.0%", "66.7%", "58.5%"),
            correctIndex = 0,
            shortcutExplanation = "Reduction = (120 - 45) / 120 = 75 / 120 = 5/8 = 62.5%."
        )
    )

    val sampleEmailScenarios: List<Pair<String, String>> = listOf(
        "Client Release Delay" to "Hi Team,\nWanted to let you know our QA environment had an auth token issue today. Because of that the release moves to Thursday 4 PM instead of today. We already patched the config and are re-running regression tests.\nThanks,\nAlex",
        "Follow-up After Interview" to "Dear Hiring Manager,\nThank you for interviewing me for the Junior Software Engineer role today. I really enjoyed discussing microservices caching and look forward to hearing about next steps.\nBest regards,\nPriya"
    )
}
