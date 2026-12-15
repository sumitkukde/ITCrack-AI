package com.example.data

import com.example.model.ChallengeCategory
import com.example.model.CodingChallenge
import com.example.model.Flashcard
import com.example.model.TechDomain
import com.example.model.TechQuizQuestion

object TechBankRepository {

    private val coreCsFlashcards = listOf(
        Flashcard(
            id = "cs_f1",
            domain = null,
            category = "Core CS • OOPS",
            frontQuestion = "What is the difference between Abstraction and Encapsulation?",
            backAnswer = "Abstraction hides implementation complexity by exposing only essential contracts (interfaces/abstract classes). Encapsulation bundles data and methods into a single unit while restricting direct access via private fields and getters/setters.",
            interviewTip = "Give a real example: PaymentGateway interface (Abstraction) vs private cardToken validation inside StripeProcessor (Encapsulation)."
        ),
        Flashcard(
            id = "cs_f2",
            domain = null,
            category = "Core CS • DBMS",
            frontQuestion = "Explain ACID properties in relational databases.",
            backAnswer = "Atomicity (all-or-nothing), Consistency (valid state transitions & constraints), Isolation (concurrent transactions don't corrupt each other), Durability (committed data survives crashes via WAL).",
            interviewTip = "Mention bank transfers as your 10-second example."
        ),
        Flashcard(
            id = "cs_f3",
            domain = null,
            category = "Core CS • OS",
            frontQuestion = "How does Virtual Memory & Paging prevent crashes?",
            backAnswer = "Virtual memory maps process logical addresses to physical RAM frames via page tables, isolating process memory spaces and swapping inactive pages to disk when RAM fills.",
            interviewTip = "Contrast page fault (OS loads from disk) vs segmentation fault (illegal memory access)."
        ),
        Flashcard(
            id = "cs_f4",
            domain = null,
            category = "Core CS • Networks",
            frontQuestion = "Why does HTTPS use both Asymmetric and Symmetric encryption?",
            backAnswer = "TLS uses asymmetric cryptography (RSA/ECDH) during the handshake to safely exchange a session key, then switches to fast symmetric encryption (AES-GCM) for bulk data transfer.",
            interviewTip = "Interviewers love hearing 'asymmetric for key exchange, symmetric for speed'."
        )
    )

    private val domainFlashcards = listOf(
        // Frontend
        Flashcard(
            id = "fe_f1",
            domain = TechDomain.FRONTEND,
            category = "Frontend • React & DOM",
            frontQuestion = "What is the difference between Controlled and Uncontrolled components in React?",
            backAnswer = "Controlled components derive input values from React state via onChange, enabling instant validation. Uncontrolled components let the DOM hold the value via refs.",
            interviewTip = "Controlled forms are best when sibling UI depends on input validation or dynamic formatting."
        ),
        Flashcard(
            id = "fe_f2",
            domain = TechDomain.FRONTEND,
            category = "Frontend • Performance",
            frontQuestion = "How do Debouncing and Throttling optimize UI performance?",
            backAnswer = "Debouncing waits until typing stops before firing (great for search bars). Throttling caps execution to once every N ms (ideal for scroll or resize listeners).",
            interviewTip = "Mention cleanup on unmount to prevent memory leaks!"
        ),
        // Backend
        Flashcard(
            id = "be_f1",
            domain = TechDomain.BACKEND,
            category = "Backend • Databases",
            frontQuestion = "When would you choose Connection Pooling and Read Replicas?",
            backAnswer = "Connection pooling reuses warm DB sockets so high concurrency doesn't exhaust DB threads. Read replicas offload heavy SELECT analytics from the primary writer node.",
            interviewTip = "Mention eventual consistency replication lag when reading immediately after writing."
        ),
        Flashcard(
            id = "be_f2",
            domain = TechDomain.BACKEND,
            category = "Backend • Security & Auth",
            frontQuestion = "How do Access Tokens and Refresh Tokens work together safely?",
            backAnswer = "Short-lived JWT Access Tokens (5-15 min) authorize fast API calls without DB hits, while HttpOnly Refresh Tokens rotate sessions safely and can be revoked server-side.",
            interviewTip = "Always emphasize HttpOnly + Secure + SameSite cookies for refresh tokens."
        ),
        // Salesforce
        Flashcard(
            id = "sf_f1",
            domain = TechDomain.SALESFORCE,
            category = "Salesforce • Governor Limits",
            frontQuestion = "Why must you NEVER put SOQL or DML inside a for-loop in Apex?",
            backAnswer = "Salesforce enforces strict synchronous Governor Limits (100 SOQL queries, 150 DML statements per transaction). Putting queries/DML inside loops crashes bulk data loads (200+ records).",
            interviewTip = "Always say: 'Collect IDs in a Set, query once into a Map, and execute one bulk DML outside the loop.'"
        ),
        Flashcard(
            id = "sf_f2",
            domain = TechDomain.SALESFORCE,
            category = "Salesforce • Security",
            frontQuestion = "Contrast Role Hierarchy, Sharing Rules, and Profiles/Permission Sets.",
            backAnswer = "Profiles/Permission Sets control object & field-level access (CRUD/FLS). OWD sets baseline record visibility, while Role Hierarchy (vertical) and Sharing Rules (horizontal) open up record-level access.",
            interviewTip = "Remember: Permission Sets extend access; they never restrict it."
        ),
        // Full-Stack
        Flashcard(
            id = "fs_f1",
            domain = TechDomain.FULLSTACK,
            category = "Full-Stack • React & State",
            frontQuestion = "Why does React require immutable state updates and unique list keys?",
            backAnswer = "React uses shallow reference equality (Object.is) to detect state changes and trigger re-renders. Stable unique keys let reconciliation match list nodes across renders without losing focus or state.",
            interviewTip = "Never use array index as a key if items can be reordered or deleted."
        ),
        Flashcard(
            id = "fs_f2",
            domain = TechDomain.FULLSTACK,
            category = "Full-Stack • APIs",
            frontQuestion = "What triggers a CORS preflight OPTIONS request?",
            backAnswer = "Browsers send an OPTIONS preflight before cross-origin requests that use non-simple methods (PUT/DELETE/PATCH), custom headers (Authorization), or application/json bodies.",
            interviewTip = "Clarify that CORS is enforced by the browser, not Postman or curl."
        ),
        // Core SWE
        Flashcard(
            id = "swe_f1",
            domain = TechDomain.CORE_SWE,
            category = "Core SWE • SOLID",
            frontQuestion = "Explain Dependency Inversion Principle (DIP) with an example.",
            backAnswer = "High-level business logic should depend on abstractions (interfaces), not concrete low-level classes (e.g., OrderService depends on NotificationSender interface rather than SmtpEmailClient directly).",
            interviewTip = "Connect DIP to unit testing with mocks/fakes."
        ),
        Flashcard(
            id = "swe_f2",
            domain = TechDomain.CORE_SWE,
            category = "Core SWE • Concurrency",
            frontQuestion = "What is the difference between Optimistic and Pessimistic Locking?",
            backAnswer = "Pessimistic locking locks rows upfront (SELECT FOR UPDATE), blocking concurrent writers. Optimistic locking reads a version/timestamp and checks it on update, retrying if a conflict occurred.",
            interviewTip = "Optimistic scales better under low contention."
        ),
        // Cloud & DevOps
        Flashcard(
            id = "cd_f1",
            domain = TechDomain.CLOUD_DEVOPS,
            category = "Cloud & DevOps • K8s",
            frontQuestion = "Difference between Kubernetes Liveness Probe and Readiness Probe?",
            backAnswer = "Readiness checks if a Pod is ready to receive traffic (removes it from Service endpoints if failing). Liveness checks if the container is deadlocked and restarts the container if it fails.",
            interviewTip = "Failing readiness should NOT restart the pod; it only stops traffic routing."
        ),
        Flashcard(
            id = "cd_f2",
            domain = TechDomain.CLOUD_DEVOPS,
            category = "Cloud & DevOps • IaC",
            frontQuestion = "How does Terraform state tracking work in teams?",
            backAnswer = "Terraform stores resource mappings in terraform.tfstate. Teams use a remote backend (e.g., S3 + DynamoDB state locking) to prevent simultaneous conflicting applies.",
            interviewTip = "Never commit .tfstate with secrets to Git!"
        ),
        // Networking & Cyber
        Flashcard(
            id = "nc_f1",
            domain = TechDomain.NETWORKING_CYBER,
            category = "Cybersecurity • OWASP",
            frontQuestion = "How do you prevent SQL Injection and CSRF?",
            backAnswer = "Prevent SQLi with parameterized queries / prepared statements (never string concatenation). Prevent CSRF with anti-CSRF tokens and SameSite=Lax/Strict cookies.",
            interviewTip = "Mention principle of least privilege on the DB user as defense-in-depth."
        ),
        Flashcard(
            id = "nc_f2",
            domain = TechDomain.NETWORKING_CYBER,
            category = "Networking • Routing",
            frontQuestion = "How does DNS resolution work from browser to IP?",
            backAnswer = "Browser cache -> OS cache -> Recursive Resolver -> Root Nameserver -> TLD (.com) Nameserver -> Authoritative Nameserver returning the A/AAAA record.",
            interviewTip = "Mention TTL (Time To Live) controlling cache freshness."
        ),
        // Data & AI/ML
        Flashcard(
            id = "da_f1",
            domain = TechDomain.DATA_AIML,
            category = "Data & AI • ML Theory",
            frontQuestion = "How do L1 (Lasso) and L2 (Ridge) regularization differ?",
            backAnswer = "L1 adds |w| penalty and drives weak feature weights to exact zero (feature selection). L2 adds w^2 penalty and shrinks weights smoothly toward zero to reduce variance.",
            interviewTip = "Note that you must standardize/scale features before applying L1/L2."
        ),
        Flashcard(
            id = "da_f2",
            domain = TechDomain.DATA_AIML,
            category = "Data & AI • SQL",
            frontQuestion = "Compare WHERE vs HAVING in SQL.",
            backAnswer = "WHERE filters individual rows BEFORE grouping/aggregation. HAVING filters aggregated groups AFTER GROUP BY is computed.",
            interviewTip = "SQL logical order: FROM -> WHERE -> GROUP BY -> HAVING -> SELECT -> ORDER BY."
        ),
        // Testing & QA
        Flashcard(
            id = "qa_f1",
            domain = TechDomain.TESTING_QA,
            category = "QA & Testing • Strategy",
            frontQuestion = "Explain the Test Automation Pyramid.",
            backAnswer = "Base: many fast Unit tests (~70%). Middle: Integration & API contract tests (~20%). Top: few critical end-to-end UI tests (~10%) because UI tests are slower and flakier.",
            interviewTip = "Highlight API tests as the highest ROI layer for regression speed."
        ),
        Flashcard(
            id = "qa_f2",
            domain = TechDomain.TESTING_QA,
            category = "QA & Testing • Metrics",
            frontQuestion = "Difference between Severity and Priority of a defect?",
            backAnswer = "Severity measures technical impact on the system (Crash = Critical). Priority measures business urgency to fix (Typo on homepage pricing = Low Severity, High Priority).",
            interviewTip = "Always give that classic High Priority / Low Severity example!"
        )
    )

    fun getFlashcardsForDomain(domain: TechDomain): List<Flashcard> {
        val specialized = domainFlashcards.filter { it.domain == domain }
        return specialized + coreCsFlashcards
    }

    private val allQuizQuestions = listOf(
        TechQuizQuestion(
            id = "q_cs1",
            domain = null,
            category = "Core CS • DBMS",
            scenario = "A query joins a 5M-row Orders table with Users on Orders.user_id frequently, causing full table scans. Which change gives the fastest read speedup?",
            options = listOf(
                "Convert VARCHAR columns to TEXT",
                "Add a B-Tree index on Orders(user_id)",
                "Normalize Users into 5 smaller tables",
                "Replace INNER JOIN with CROSS JOIN"
            ),
            correctIndex = 1,
            rationale = "A B-Tree index on the foreign key Orders(user_id) turns O(n) sequential scans into O(log n) index seeks."
        ),
        TechQuizQuestion(
            id = "q_fe1",
            domain = TechDomain.FRONTEND,
            category = "Frontend • Performance",
            scenario = "Users notice layout shifting when product images finish loading on mobile, hurting CLS score. What is the cleanest fix?",
            options = listOf(
                "Wrap every image in setTimeout",
                "Set explicit width/height or CSS aspect-ratio placeholders on image containers",
                "Convert all PNGs into inline base64 strings",
                "Disable browser caching"
            ),
            correctIndex = 1,
            rationale = "Explicit aspect-ratio or width/height lets the browser reserve exact space before the image bytes arrive, keeping CLS near 0."
        ),
        TechQuizQuestion(
            id = "q_be1",
            domain = TechDomain.BACKEND,
            category = "Backend • Scalability",
            scenario = "A single endpoint sends welcome emails synchronously inside the HTTP POST signup request, making signup take 4.5s. What should you change?",
            options = listOf(
                "Return 202/201 immediately after DB commit and push email dispatch onto an async message queue",
                "Increase the client timeout to 30 seconds",
                "Move email sending to SQL triggers",
                "Retry the POST request 3 times from the frontend"
            ),
            correctIndex = 0,
            rationale = "Offloading slow third-party I/O to background workers keeps signup latency <150ms and improves fault tolerance with queue retries."
        ),
        TechQuizQuestion(
            id = "q_sf1",
            domain = TechDomain.SALESFORCE,
            category = "Salesforce • Apex",
            scenario = "You need to update a Parent Account field whenever any child Opportunity closes Won, even when 200 Opportunities are imported via Data Loader.",
            options = listOf(
                "Query Account inside the Trigger.new loop and call update inside the loop",
                "Collect AccountIds in a Set, query Accounts once into a Map, update a List once outside the loop",
                "Use @future(callout=true) inside the loop for each record",
                "Disable validation rules during Data Loader runs"
            ),
            correctIndex = 1,
            rationale = "Bulkification with Set + Map + single DML keeps SOQL=1 and DML=1 regardless of batch size (up to 200)."
        ),
        TechQuizQuestion(
            id = "q_fs1",
            domain = TechDomain.FULLSTACK,
            category = "Full-Stack • Backend",
            scenario = "Users complain that clicking 'Pay Now' twice due to slow Wi-Fi charges their card twice. What backend pattern prevents duplicate charges?",
            options = listOf(
                "Disable CORS headers",
                "Require an Idempotency-Key header stored in Redis/DB per payment attempt",
                "Switch from POST to GET",
                "Increase the HTTP timeout to 120 seconds"
            ),
            correctIndex = 1,
            rationale = "An Idempotency-Key ensures retries return the original transaction result instead of executing a second charge."
        ),
        TechQuizQuestion(
            id = "q_swe1",
            domain = TechDomain.CORE_SWE,
            category = "Core SWE • Design",
            scenario = "You need an in-memory LRU Cache supporting both get(key) and put(key, val) in O(1) time complexity. Which data structures combine to achieve this?",
            options = listOf(
                "Binary Search Tree + Stack",
                "HashMap + Doubly Linked List",
                "ArrayList + Min-Heap",
                "Trie + Queue"
            ),
            correctIndex = 1,
            rationale = "HashMap gives O(1) key lookup to list nodes, while Doubly Linked List gives O(1) move-to-front and tail eviction."
        ),
        TechQuizQuestion(
            id = "q_cd1",
            domain = TechDomain.CLOUD_DEVOPS,
            category = "Cloud & DevOps • Containers",
            scenario = "A Docker image built for a Python microservice is 1.4 GB and slows down CI/CD pulls. What is the cleanest fix?",
            options = listOf(
                "Use a multi-stage Dockerfile with python:3.12-slim and .dockerignore",
                "Run apt-get upgrade inside every layer",
                "Copy the entire .git history into the final image",
                "Switch from Alpine/Slim to full Ubuntu Desktop"
            ),
            correctIndex = 0,
            rationale = "Multi-stage builds discard build compilers in the final stage, and slim base images + .dockerignore shrink size dramatically."
        ),
        TechQuizQuestion(
            id = "q_nc1",
            domain = TechDomain.NETWORKING_CYBER,
            category = "Networking & Cyber • Security",
            scenario = "A web endpoint accepts `/invoice?id=1042` and returns invoice #1042 without verifying if the logged-in user owns it. Which vulnerability is this?",
            options = listOf(
                "Buffer Overflow",
                "Broken Object Level Authorization (IDOR / BOLA)",
                "DNS Cache Poisoning",
                "ARP Spoofing"
            ),
            correctIndex = 1,
            rationale = "Failing to verify object ownership on an identifier parameter is classic IDOR / Broken Object Level Authorization (#1 in OWASP API Top 10)."
        ),
        TechQuizQuestion(
            id = "q_da1",
            domain = TechDomain.DATA_AIML,
            category = "Data & AI • Modeling",
            scenario = "Your fraud classifier hits 99.5% accuracy on a dataset where only 0.5% of transactions are fraud, yet catches zero actual fraud cases. What went wrong?",
            options = listOf(
                "Accuracy paradox due to severe class imbalance; inspect Precision-Recall / F1 and use class weights or SMOTE",
                "Learning rate was too small",
                "The dataset has too many columns",
                "You need more linear activation functions"
            ),
            correctIndex = 0,
            rationale = "Predicting 'not fraud' on every row yields 99.5% accuracy! Imbalanced classification requires PR-AUC, F1, threshold tuning, or resampling."
        ),
        TechQuizQuestion(
            id = "q_qa1",
            domain = TechDomain.TESTING_QA,
            category = "Testing & QA • API",
            scenario = "A REST API returns HTTP 200 OK with `{ \"error\": \"Invalid token\" }` instead of HTTP 401. Why should QA log this as a defect?",
            options = listOf(
                "Because HTTP 200 breaks REST contract semantics, client error interceptors, and monitoring alerts",
                "Because JSON cannot contain an 'error' key",
                "Because 401 is faster to serialize",
                "It is not a defect if the message is readable"
            ),
            correctIndex = 0,
            rationale = "Client SDKs, API gateways, and observability tools rely on accurate HTTP status codes (401 Unauthorized / 403 Forbidden)."
        )
    )

    fun getQuizForDomain(domain: TechDomain): List<TechQuizQuestion> {
        return allQuizQuestions.filter { it.domain == domain } + allQuizQuestions.filter { it.domain == null }
    }

    fun getChallengesForDomain(domain: TechDomain): List<CodingChallenge> {
        val dsaChallenges = listOf(
            CodingChallenge(
                id = "dsa_1",
                domain = null,
                category = ChallengeCategory.DSA,
                difficulty = "Easy • Array",
                title = "Two Sum (Target Pair Indices)",
                problemStatement = "Given an integer array nums and an integer target, return indices of the two numbers such that they add up to target in O(n) time.",
                starterCode = """fun twoSum(nums: IntArray, target: Int): IntArray {
    // Write your O(n) solution using a HashMap
    return intArrayOf()
}""",
                referenceSolution = """fun twoSum(nums: IntArray, target: Int): IntArray {
    val seen = HashMap<Int, Int>()
    for (i in nums.indices) {
        val complement = target - nums[i]
        seen[complement]?.let { return intArrayOf(it, i) }
        seen[nums[i]] = i
    }
    return intArrayOf()
}""",
                complexityNote = "Time: O(n) single pass • Space: O(n) hash map"
            ),
            CodingChallenge(
                id = "dsa_2",
                domain = null,
                category = ChallengeCategory.DSA,
                difficulty = "Medium • String",
                title = "Valid Parentheses & Bracket Matcher",
                problemStatement = "Given a string s containing '(', ')', '{', '}', '[', ']', determine if the input brackets open and close in the exact valid order.",
                starterCode = """def is_valid(s: str) -> bool:
    # Use a stack to match opening & closing brackets
    pass""",
                referenceSolution = """def is_valid(s: str) -> bool:
    pairs = {')': '(', '}': '{', ']': '['}
    stack = []
    for ch in s:
        if ch in pairs:
            if not stack or stack.pop() != pairs[ch]:
                return False
        else:
            stack.append(ch)
    return len(stack) == 0""",
                complexityNote = "Time: O(n) • Space: O(n) worst-case stack"
            )
        )

        val sqlChallenges = listOf(
            CodingChallenge(
                id = "sql_1",
                domain = null,
                category = ChallengeCategory.SQL,
                difficulty = "Medium • Joins & Aggregation",
                title = "Top 2 Highest-Paid Employees Per Department",
                problemStatement = "Given Employees(id, name, salary, dept_id) and Departments(id, dept_name), return the top 2 salaries per department handling ties cleanly.",
                starterCode = """-- Write SQL using DENSE_RANK() and a CTE
WITH RankedSalaries AS (
    SELECT ...
)
SELECT * FROM RankedSalaries;""",
                referenceSolution = """WITH RankedSalaries AS (
    SELECT d.dept_name,
           e.name,
           e.salary,
           DENSE_RANK() OVER (PARTITION BY e.dept_id ORDER BY e.salary DESC) AS rnk
    FROM Employees e
    INNER JOIN Departments d ON e.dept_id = d.id
)
SELECT dept_name, name, salary
FROM RankedSalaries
WHERE rnk <= 2;""",
                complexityNote = "Window sort O(n log n) • Index on (dept_id, salary DESC) speeds partitioning"
            ),
            CodingChallenge(
                id = "sql_2",
                domain = null,
                category = ChallengeCategory.SQL,
                difficulty = "Easy • Left Join",
                title = "Find Customers Who Never Placed an Order",
                problemStatement = "Given Customers(id, name) and Orders(id, customer_id, total), return all customers with zero orders.",
                starterCode = """SELECT c.id, c.name
FROM Customers c
-- Complete the join and filter""",
                referenceSolution = """SELECT c.id, c.name
FROM Customers c
LEFT JOIN Orders o ON c.id = o.customer_id
WHERE o.id IS NULL;""",
                complexityNote = "Time: O(n + m) hash/merge join • Prefer NOT EXISTS or LEFT JOIN IS NULL over NOT IN (null-safe)"
            )
        )

        val domainChallenge = when (domain) {
            TechDomain.FRONTEND -> CodingChallenge(
                id = "dom_fe",
                domain = TechDomain.FRONTEND,
                category = ChallengeCategory.DOMAIN,
                difficulty = "Frontend • React / JS",
                title = "Build Debounced Search Hook (useDebounce)",
                problemStatement = "Write a custom React/TypeScript hook useDebounce(value, delayMs) that delays updating the returned value until typing pauses.",
                starterCode = """function useDebounce(value, delayMs = 300) {
  // Use useState and useEffect with cleanup timer
}""",
                referenceSolution = """function useDebounce(value, delayMs = 300) {
  const [debounced, setDebounced] = useState(value);
  useEffect(() => {
    const id = setTimeout(() => setDebounced(value), delayMs);
    return () => clearTimeout(id);
  }, [value, delayMs]);
  return debounced;
}""",
                complexityNote = "Time: O(1) per render • Cleanup timer prevents stale API race conditions"
            )
            TechDomain.BACKEND -> CodingChallenge(
                id = "dom_be",
                domain = TechDomain.BACKEND,
                category = ChallengeCategory.DOMAIN,
                difficulty = "Backend • API Rate Guard",
                title = "Sliding Window Request Rate Limiter",
                problemStatement = "Implement allowRequest(userId, nowMs) allowing max 5 requests per 60 seconds per user cleanly in memory.",
                starterCode = """class RateLimiter {
  allowRequest(userId, nowMs) {
    // Evict timestamps older than 60_000ms and check count < 5
  }
}""",
                referenceSolution = """class RateLimiter {
  constructor() { this.logs = new Map(); }
  allowRequest(userId, nowMs) {
    const windowStart = nowMs - 60000;
    const queue = (this.logs.get(userId) || []).filter(t => t > windowStart);
    if (queue.length >= 5) {
      this.logs.set(userId, queue);
      return false;
    }
    queue.push(nowMs);
    this.logs.set(userId, queue);
    return true;
  }
}""",
                complexityNote = "Bounded O(k) per user where k <= limit • Production: use Redis ZSET"
            )
            TechDomain.SALESFORCE -> CodingChallenge(
                id = "dom_sf",
                domain = TechDomain.SALESFORCE,
                category = ChallengeCategory.DOMAIN,
                difficulty = "Salesforce • Apex Trigger",
                title = "Bulkified Opportunity Count Rollup on Account",
                problemStatement = "Write a bulkified Apex helper that updates Account.Open_Opps__c whenever Opportunities are inserted or updated without SOQL inside loops.",
                starterCode = """public with sharing class OpportunityHelper {
    public static void updateOpenCount(List<Opportunity> opps) {
        // 1. Collect AccountIds
        // 2. Aggregate SOQL COUNT(Id) GROUP BY AccountId
        // 3. Bulk update Accounts
    }
}""",
                referenceSolution = """public with sharing class OpportunityHelper {
    public static void updateOpenCount(List<Opportunity> opps) {
        Set<Id> acctIds = new Set<Id>();
        for (Opportunity o : opps) {
            if (o.AccountId != null) acctIds.add(o.AccountId);
        }
        if (acctIds.isEmpty()) return;

        Map<Id, Account> toUpdate = new Map<Id, Account>();
        for (Id idVal : acctIds) {
            toUpdate.put(idVal, new Account(Id = idVal, Open_Opps__c = 0));
        }
        for (AggregateResult ar : [
            SELECT AccountId accId, COUNT(Id) cnt
            FROM Opportunity
            WHERE AccountId IN :acctIds AND IsClosed = false
            GROUP BY AccountId
        ]) {
            Id accId = (Id) ar.get('accId');
            toUpdate.get(accId).Open_Opps__c = (Decimal) ar.get('cnt');
        }
        update toUpdate.values();
    }
}""",
                complexityNote = "Governor Usage: 1 SOQL query, 1 DML statement for up to 200 records"
            )
            TechDomain.FULLSTACK -> CodingChallenge(
                id = "dom_fs",
                domain = TechDomain.FULLSTACK,
                category = ChallengeCategory.DOMAIN,
                difficulty = "Full-Stack • JavaScript",
                title = "Implement Debounce Utility for Search Input",
                problemStatement = "Write a clean ES6 debounce(fn, delayMs) wrapper so rapid typing only triggers the API search after the user pauses.",
                starterCode = """function debounce(fn, delayMs = 300) {
  // Clear prior timer and schedule fn(...args)
}""",
                referenceSolution = """function debounce(fn, delayMs = 300) {
  let timerId = null;
  return function (...args) {
    if (timerId) clearTimeout(timerId);
    timerId = setTimeout(() => {
      fn.apply(this, args);
    }, delayMs);
  };
}""",
                complexityNote = "Time: O(1) per keystroke • Prevents N-1 redundant network calls"
            )
            TechDomain.CORE_SWE -> CodingChallenge(
                id = "dom_swe",
                domain = TechDomain.CORE_SWE,
                category = ChallengeCategory.DOMAIN,
                difficulty = "Core SWE • Concurrency",
                title = "Thread-Safe Singleton with Double-Checked Locking",
                problemStatement = "Implement a lazy thread-safe Singleton in Java/Kotlin avoiding synchronized lock overhead after initialization.",
                starterCode = """public final class ConfigManager {
    // Declare volatile instance & double-checked getInstance()
}""",
                referenceSolution = """public final class ConfigManager {
    private static volatile ConfigManager instance;
    private ConfigManager() {}

    public static ConfigManager getInstance() {
        if (instance == null) {
            synchronized (ConfigManager.class) {
                if (instance == null) {
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }
}""",
                complexityNote = "volatile prevents instruction reordering; O(1) lock-free reads after init"
            )
            TechDomain.CLOUD_DEVOPS -> CodingChallenge(
                id = "dom_cd",
                domain = TechDomain.CLOUD_DEVOPS,
                category = ChallengeCategory.DOMAIN,
                difficulty = "DevOps • Dockerfile",
                title = "Multi-Stage Non-Root Production Dockerfile",
                problemStatement = "Harden a Node.js Dockerfile using a builder stage, slim runtime, and non-root user for Kubernetes security compliance.",
                starterCode = """# Stage 1: Build
FROM node:20-alpine AS builder
WORKDIR /app
# Install deps & build

# Stage 2: Non-root runtime""",
                referenceSolution = """FROM node:20-alpine AS builder
WORKDIR /app
COPY package*.json ./
RUN npm ci --only=production

FROM node:20-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=builder /app/node_modules ./node_modules
COPY . .
USER appuser
EXPOSE 8080
CMD ["node", "server.js"]""",
                complexityNote = "Reduces attack surface (no root) & shrinks image size by >60%"
            )
            TechDomain.NETWORKING_CYBER -> CodingChallenge(
                id = "dom_nc",
                domain = TechDomain.NETWORKING_CYBER,
                category = ChallengeCategory.DOMAIN,
                difficulty = "Security • Python/SQL",
                title = "Patch Vulnerable SQL Login Query",
                problemStatement = "Fix the SQL injection vulnerability in this Python login function and verify password hash safely.",
                starterCode = """def authenticate(cursor, email, password_hash):
    # VULNERABLE: f"SELECT id FROM users WHERE email='{email}'..."
    pass""",
                referenceSolution = """import hmac

def authenticate(cursor, email: str, password_hash: str) -> bool:
    cursor.execute(
        "SELECT id, password_hash FROM users WHERE email = %s LIMIT 1",
        (email,)
    )
    row = cursor.fetchone()
    if not row:
        return False
    return hmac.compare_digest(row[1], password_hash)""",
                complexityNote = "Parameterized query blocks SQLi; hmac.compare_digest prevents timing attacks"
            )
            TechDomain.DATA_AIML -> CodingChallenge(
                id = "dom_da",
                domain = TechDomain.DATA_AIML,
                category = ChallengeCategory.DOMAIN,
                difficulty = "Data & AI • Python",
                title = "Compute Cosine Similarity Safely (Zero-Norm Guard)",
                problemStatement = "Write a NumPy/Python function to compute cosine similarity between two embedding vectors, guarding against zero-norm division.",
                starterCode = """import numpy as np

def cosine_similarity(a: np.ndarray, b: np.ndarray) -> float:
    # Handle zero-magnitude vectors cleanly
    pass""",
                referenceSolution = """import numpy as np

def cosine_similarity(a: np.ndarray, b: np.ndarray) -> float:
    norm_a = np.linalg.norm(a)
    norm_b = np.linalg.norm(b)
    if norm_a == 0.0 or norm_b == 0.0:
        return 0.0
    return float(np.dot(a, b) / (norm_a * norm_b))""",
                complexityNote = "Time: O(d) where d = embedding dimension • Prevents NaN crashes"
            )
            TechDomain.TESTING_QA -> CodingChallenge(
                id = "dom_qa",
                domain = TechDomain.TESTING_QA,
                category = ChallengeCategory.DOMAIN,
                difficulty = "QA • Selenium Explicit Wait",
                title = "Eliminate Flaky Thread.sleep in Checkout Test",
                problemStatement = "Refactor a brittle Thread.sleep(5000) login assertion to use WebDriverWait for clickable checkout button.",
                starterCode = """// Replace Thread.sleep(5000) with explicit WebDriverWait
WebElement btn = driver.findElement(By.id("checkoutBtn"));
btn.click();""",
                referenceSolution = """WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
WebElement btn = wait.until(
    ExpectedConditions.elementToBeClickable(By.id("checkoutBtn"))
);
btn.click();""",
                complexityNote = "Polls every 500ms and proceeds immediately when ready — cuts suite runtime & flakiness"
            )
        }
        return listOf(domainChallenge) + dsaChallenges + sqlChallenges
    }

    fun getSampleResume(domain: TechDomain): String = when (domain) {
        TechDomain.FRONTEND -> "Frontend Developer | Proficient in HTML5, CSS3, TypeScript, React & Tailwind CSS. Built accessible e-commerce storefront optimizing LCP from 3.4s to 1.2s with lazy routes, reusable hooks, and responsive design."
        TechDomain.BACKEND -> "Backend Engineer | Built high-throughput REST APIs using Node.js/FastAPI, PostgreSQL & Redis. Designed JWT refresh rotation, idempotent payment webhooks, and SQL composite indexing cutting p95 latency by 45%."
        TechDomain.SALESFORCE -> "B.Tech CS Graduate | Salesforce Certified Administrator & Platform Developer I | Built Lead-to-Order Automation with Flows, Bulkified Apex Triggers, and LWC Dashboard cutting manual sales entry by 35%. Strong in SOQL, Sharing Rules, and REST integrations."
        TechDomain.FULLSTACK -> "Final-Year Software Engineer | Built SaaS Task Hub using React, TypeScript, Node.js/Express, PostgreSQL & Redis. Implemented JWT auth, pagination, and reduced API p95 latency by 40%. Solved 220+ DSA problems."
        TechDomain.CORE_SWE -> "Computer Science Graduate | Proficient in Java, Python, OOPS, Data Structures & Algorithms. Built multithreaded Distributed Rate Limiter & URL Shortener with consistent hashing and MySQL indexing."
        TechDomain.CLOUD_DEVOPS -> "Cloud & DevOps Associate | AWS Certified Cloud Practitioner | Automated CI/CD pipelines with GitHub Actions, Docker multi-stage builds, Terraform VPC provisioning, and Kubernetes rolling deployments."
        TechDomain.NETWORKING_CYBER -> "Cybersecurity & Network Analyst Intern | Hands-on with Wireshark packet analysis, subnetting, Nmap, OWASP ZAP vulnerability remediation, TLS hardening, and IAM least-privilege audits."
        TechDomain.DATA_AIML -> "Data Science & Analytics Graduate | Built Customer Churn Predictor (XGBoost, F1=0.87) & Executive Sales Power BI Dashboard using Python, Pandas, SQL Window Functions, and Scikit-learn."
        TechDomain.TESTING_QA -> "QA Automation Engineer | Built Selenium + TestNG Page Object framework (85% regression coverage) and Postman/REST Assured API validation suites in Agile Scrum sprints."
    }
}
