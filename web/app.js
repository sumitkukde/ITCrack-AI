(function () {
  const ACCOUNTS_KEY = 'itcrack_ai_accounts_v2';
  const ACTIVE_EMAIL_KEY = 'itcrack_ai_active_email_v2';
  const LEGACY_STATE_KEY = 'itcrack_ai_web_state_v1';
  const BYOK_KEY = 'itcrack_ai_byok_v1';

  const DOMAINS = {
    frontend: {
      id: 'frontend',
      label: 'Frontend Developer',
      shortLabel: 'Frontend',
      code: 'FE',
      tagline: 'React, TypeScript, DOM & Web Perf',
      summary: 'Master React state, Next.js SSR, CSS architecture, Accessibility & Core Web Vitals.',
      skills: ['React & Hooks', 'TypeScript', 'Tailwind / CSS Grid', 'Core Web Vitals', 'REST / GraphQL UI'],
      explainer:
        'Frontend development builds everything users see and click inside the browser. Think of HTML as the skeleton, CSS as the styling, and JavaScript/React as the interactive brain. Modern frontend engineers optimize rendering speed so pages respond in milliseconds. In interviews, focus on state management, browser event loops, and accessible UI patterns.',
      flashcards: [
        { q: 'Virtual DOM vs Real DOM', a: 'React diffs a lightweight JS tree in memory and batches minimal updates to the slow browser DOM.' },
        { q: 'Closure in JavaScript', a: 'A function retaining access to its lexical scope variables even after the outer function returns.' },
        { q: 'Debounce vs Throttle', a: 'Debounce waits for a pause after events stop; throttle runs at most once per fixed time interval.' },
        { q: 'LCP & CLS (Web Vitals)', a: 'LCP measures largest visible paint speed; CLS measures unexpected layout shifts during load.' }
      ],
      quiz: {
        q: 'Your React product table lags when typing into a search filter across 5,000 rows. What is the first practical optimization?',
        options: [
          'Debounce the search input and virtualize visible table rows',
          'Move CSS styles into inline JavaScript objects',
          'Disable React StrictMode in production'
        ],
        answer: 0,
        why: 'Debouncing reduces re-render frequency while windowing/virtualization renders only rows visible in the viewport.'
      },
      coding: {
        title: 'Build a Debounced Search Hook (Frontend Coding)',
        prompt: 'Implement useDebounce(value, delayMs) or write a pure debounce(fn, wait) utility that cancels pending timers on rapid input.',
        starter: 'function debounce(fn, wait) {\n  let timerId;\n  return function (...args) {\n    clearTimeout(timerId);\n    timerId = setTimeout(() => fn.apply(this, args), wait);\n  };\n}',
        complexity: 'Time O(1) per call | Space O(1) closure timer'
      },
      resume: {
        title: 'Frontend Developer Intern — Sample Impact Bullets',
        bullets: [
          'Built a reusable React + TypeScript component library (24 components) cutting UI bug reports by 35%.',
          'Reduced Largest Contentful Paint from 3.4s to 1.6s via route code-splitting and WebP image preloading.',
          'Implemented WCAG AA keyboard navigation and ARIA labels across checkout and onboarding flows.'
        ]
      }
    },
    backend: {
      id: 'backend',
      label: 'Backend Developer',
      shortLabel: 'Backend',
      code: 'BE',
      tagline: 'APIs, Databases, Caching & Scale',
      summary: 'Design resilient REST/gRPC APIs, SQL indexing, Redis caching & distributed locks.',
      skills: ['Node / Java / Go / Python', 'PostgreSQL & Indexing', 'Redis Caching', 'JWT & OAuth2 Auth', 'Message Queues'],
      explainer:
        'Backend engineering powers the hidden server, database, and business rules behind every button tap. Imagine a restaurant kitchen receiving waiter orders (APIs), checking pantry stock (Database), and plating fast dishes (Redis Cache). Interviewers look for clean API contracts, N+1 query fixes, and safe concurrency.',
      flashcards: [
        { q: 'Database Index Trade-off', a: 'B-Tree indexes make SELECT queries fast (O log n) but slightly slow down INSERT/UPDATE due to index maintenance.' },
        { q: 'Idempotency Key', a: 'Ensures retrying a payment POST request due to network timeout never charges the customer twice.' },
        { q: 'ACID Transactions', a: 'Atomicity, Consistency, Isolation, Durability guarantee reliable bank/inventory writes on crashes.' },
        { q: 'Rate Limiting (Token Bucket)', a: 'Protects APIs from abusive traffic spikes using fixed-capacity refilling request buckets.' }
      ],
      quiz: {
        q: 'Your GET /orders endpoint suddenly executes 101 SQL queries for 100 orders. What bug occurred?',
        options: [
          'N+1 query problem — fetch related items using a JOIN or batch IN clause',
          'DNS TTL expiry on localhost',
          'CORS preflight misconfiguration'
        ],
        answer: 0,
        why: 'Fetching 1 parent list plus 1 child query per row creates N+1 roundtrips; eager JOIN or batched WHERE IN solves it.'
      },
      coding: {
        title: 'LRU Cache / Rate Limiter (Backend Coding)',
        prompt: 'Design a sliding-window API rate limiter allowing max K requests per 60 seconds per userId.',
        starter: 'class RateLimiter {\n  constructor(limit = 5, windowMs = 60000) {\n    this.limit = limit;\n    this.windowMs = windowMs;\n    this.hits = new Map();\n  }\n  allow(userId, now = Date.now()) {\n    const arr = (this.hits.get(userId) || []).filter(t => now - t < this.windowMs);\n    if (arr.length >= this.limit) return false;\n    arr.push(now);\n    this.hits.set(userId, arr);\n    return true;\n  }\n}',
        complexity: 'Time O(K) amortized per request | Space O(U * K)'
      },
      resume: {
        title: 'Backend Developer Intern — Sample Impact Bullets',
        bullets: [
          'Designed REST APIs in Spring Boot / Node.js handling 4,000+ daily active requests with p95 latency under 85ms.',
          'Eliminated N+1 queries and added composite PostgreSQL indexes, improving dashboard query speed by 62%.',
          'Integrated Redis rate limiting and JWT refresh-token rotation to secure student authentication flows.'
        ]
      }
    },
    salesforce: {
      id: 'salesforce',
      label: 'Salesforce Developer',
      shortLabel: 'Salesforce',
      code: 'SF',
      tagline: 'Apex, LWC, Flows & CRM Architecture',
      summary: 'Build governor-safe Apex triggers, Lightning Web Components, SOQL & Flows.',
      skills: ['Apex & Triggers', 'Lightning Web Components', 'SOQL / SOSL', 'Salesforce Flows', 'Governor Limits & Security'],
      explainer:
        'Salesforce development customizes the world’s largest cloud CRM platform for sales, service, and enterprise workflows. Because thousands of companies share multi-tenant servers, Salesforce enforces strict Governor Limits like max 100 SOQL queries per transaction. Great candidates bulkify every trigger using Maps and prefer Flows before custom Apex.',
      flashcards: [
        { q: 'Trigger Bulkification', a: 'Never run SOQL or DML inside a for-loop; collect IDs in a Set and query/update Lists outside loops.' },
        { q: 'With Sharing vs Without Sharing', a: 'With Sharing enforces the running user’s record-level sharing rules; always default to it for security.' },
        { q: 'Flow vs Apex', a: 'Use declarative Flows for standard automation; use Apex for complex multi-object logic or callouts.' },
        { q: 'Governor Limits', a: '100 synchronous SOQL queries, 150 DML statements, and 10s CPU time limit per transaction.' }
      ],
      quiz: {
        q: 'An Account after-update trigger fails with "Too many SOQL queries: 101" during a 200-record Data Loader import. Why?',
        options: [
          'A SOQL query is inside the Trigger.new for-loop instead of bulkified with a Set/Map',
          'Lightning Web Components disabled caching',
          'The org sandbox expired'
        ],
        answer: 0,
        why: 'Bulk imports pass up to 200 records per chunk. Any SOQL inside a loop immediately breaches the 100-SOQL governor limit.'
      },
      coding: {
        title: 'Bulkified Apex Contact Counter Trigger Handler',
        prompt: 'Write an Apex helper pattern using AggregateResult or Map<Id, Account> with zero SOQL inside loops.',
        starter: 'public with sharing class AccountTriggerHandler {\n  public static void updateContactCount(Set<Id> accountIds) {\n    Map<Id, Integer> counts = new Map<Id, Integer>();\n    for (AggregateResult ar : [SELECT AccountId accId, COUNT(Id) cnt FROM Contact WHERE AccountId IN :accountIds GROUP BY AccountId]) {\n      counts.put((Id)ar.get(\'accId\'), (Integer)ar.get(\'cnt\'));\n    }\n    List<Account> toUpdate = new List<Account>();\n    for (Id id : accountIds) {\n      toUpdate.add(new Account(Id = id, Active_Contacts__c = counts.containsKey(id) ? counts.get(id) : 0));\n    }\n    if (!toUpdate.isEmpty()) update toUpdate;\n  }\n}',
        complexity: '1 SOQL query + 1 DML statement for all 200 records'
      },
      resume: {
        title: 'Salesforce Developer Intern — Sample Impact Bullets',
        bullets: [
          'Built bulkified Apex triggers and Batch Apex jobs processing 50,000+ Lead records safely within Governor Limits.',
          'Developed modular Lightning Web Components (LWC) with wire adapters reducing agent case-handling time by 28%.',
          'Automated multi-stage Opportunity approvals using Record-Triggered Flows and 92% Apex test coverage.'
        ]
      }
    },
    fullstack: {
      id: 'fullstack',
      label: 'Full-Stack Developer',
      shortLabel: 'Full-Stack',
      code: 'FS',
      tagline: 'End-to-End Web Apps & Cloud Deploy',
      summary: 'Ship complete products from React/Next.js frontend to REST/GraphQL APIs & DBs.',
      skills: ['Next.js / React', 'Node.js / Express / Spring', 'PostgreSQL & Prisma', 'Docker & CI/CD', 'Auth & Payments'],
      explainer:
        'Full-Stack engineers bridge both user experience in the browser and persistent business logic on servers. Like an architect who designs both the house interior and its plumbing, you make frontend forms talk cleanly to databases and authentication. Startups and product teams prize full-stack devs who ship end-to-end features fast.',
      flashcards: [
        { q: 'CORS (Cross-Origin Resource Sharing)', a: 'Browser security header policy controlling which frontend origins may call your backend API.' },
        { q: 'SSR vs CSR', a: 'Server-Side Rendering sends ready HTML for SEO and fast first paint; Client-Side Rendering builds DOM via JS.' },
        { q: 'JWT vs Session Cookies', a: 'HttpOnly cookies prevent XSS token theft; stateless JWTs simplify multi-service horizontal scaling.' },
        { q: 'Schema Validation (Zod / DTO)', a: 'Validate request payloads on both UI and server boundary so malformed data never hits your DB.' }
      ],
      quiz: {
        q: 'When storing an auth token in a web app, why is an HttpOnly Secure cookie safer against XSS than localStorage?',
        options: [
          'JavaScript (including malicious XSS scripts) cannot read document.cookie when HttpOnly is enabled',
          'HttpOnly compresses JSON payloads automatically',
          'localStorage only supports numbers'
        ],
        answer: 0,
        why: 'If an attacker injects script via XSS, they can read localStorage directly, whereas HttpOnly cookies are invisible to JS.'
      },
      coding: {
        title: 'End-to-End Idempotent Order API',
        prompt: 'Write a clean API controller validating input, deduplicating by requestId, and returning 201 Created.',
        starter: 'async function createOrder(req, res, db) {\n  const { userId, items, idempotencyKey } = req.body;\n  if (!userId || !Array.isArray(items) || !items.length) return res.status(400).json({ error: "Invalid order" });\n  const existing = await db.orders.findUnique({ where: { idempotencyKey } });\n  if (existing) return res.status(200).json(existing);\n  const created = await db.orders.create({ data: { userId, items, idempotencyKey } });\n  return res.status(201).json(created);\n}',
        complexity: 'Time O(1) indexed lookup | Safe against duplicate form clicks'
      },
      resume: {
        title: 'Full-Stack Developer — Sample Impact Bullets',
        bullets: [
          'Shipped a full-stack placement portal using Next.js, Node.js, and PostgreSQL serving 1,200+ students.',
          'Implemented OAuth2 + HttpOnly cookie auth, Zod payload validation, and automated GitHub Actions CI/CD.',
          'Built real-time notification feeds and PDF report generation reducing manual mentor review time by 40%.'
        ]
      }
    },
    core_swe: {
      id: 'core_swe',
      label: 'Software Dev (SDE / DSA)',
      shortLabel: 'SDE / DSA',
      code: 'SWE',
      tagline: 'DSA, OOP & System Design',
      summary: 'Crack FAANG & product SDE loops: Arrays, Trees, Graphs, DP & Low-Level Design.',
      skills: ['Arrays, Trees & Graphs', 'Dynamic Programming', 'OOP & SOLID Design', 'Concurrency & OS', 'System Design Basics'],
      explainer:
        'Core Software Development focuses on problem-solving foundations: writing fast algorithms, clean Object-Oriented code, and scalable system blueprints. Think of Data Structures as choosing the right toolbox—HashMaps for instant lookup, Heaps for top-K priorities, and Graphs for networks. Product companies test both Big-O thinking and edge-case discipline.',
      flashcards: [
        { q: 'HashMap vs Binary Search Tree', a: 'HashMap gives O(1) average lookup unordered; balanced BST gives O(log n) lookup while keeping keys sorted.' },
        { q: 'BFS vs DFS', a: 'BFS uses a Queue to find shortest unweighted paths; DFS uses recursion/Stack for cycles and topological sort.' },
        { q: 'SOLID — Single Responsibility', a: 'A class should have one reason to change, keeping business rules decoupled from DB/UI transport.' },
        { q: 'Memoization vs Tabulation', a: 'Top-down recursion + cache vs bottom-up iterative DP table eliminating recursion stack overhead.' }
      ],
      quiz: {
        q: 'You need to continuously find the Kth largest score in a live leaderboard stream. Which structure is optimal?',
        options: [
          'Min-Heap of size K — O(log K) per insert and O(1) peek',
          'Re-sorting the full array on every new score',
          'Singly linked list'
        ],
        answer: 0,
        why: 'A min-heap of size K keeps the K largest scores seen so far; its root is always the Kth largest in O(1).'
      },
      coding: {
        title: 'Two Sum / Sliding Window Template',
        prompt: 'Solve Two Sum in O(n) time using a single HashMap pass.',
        starter: 'function twoSum(nums, target) {\n  const seen = new Map();\n  for (let i = 0; i < nums.length; i++) {\n    const need = target - nums[i];\n    if (seen.has(need)) return [seen.get(need), i];\n    seen.set(nums[i], i);\n  }\n  return [];\n}',
        complexity: 'Time O(n) | Space O(n)'
      },
      resume: {
        title: 'SDE / Software Developer — Sample Impact Bullets',
        bullets: [
          'Solved 350+ DSA problems across Trees, Graphs, and Dynamic Programming with consistent Top-10% contest rankings.',
          'Refactored a legacy order-matching engine using Strategy & Factory patterns, reducing cyclomatic complexity by 45%.',
          'Built a multi-threaded task scheduler in Java/Kotlin handling 10k concurrent jobs with thread-safe queues.'
        ]
      }
    },
    cloud_devops: {
      id: 'cloud_devops',
      label: 'Cloud & DevOps Engineer',
      shortLabel: 'Cloud / DevOps',
      code: 'OPS',
      tagline: 'AWS, Docker, Kubernetes & CI/CD',
      summary: 'Automate infrastructure with Terraform, containers, K8s pods & zero-downtime pipelines.',
      skills: ['Docker & Containers', 'Kubernetes (K8s)', 'AWS / GCP Core Services', 'Terraform IaC', 'CI/CD & Observability'],
      explainer:
        'Cloud & DevOps bridges software code and live production servers reliably. Docker packs your app plus dependencies into a portable shipping container, Kubernetes orchestrates thousands of containers automatically, and CI/CD runs tests + deploys on every git push. Recruiters look for debugging mindset, Linux basics, and zero-downtime deployment skills.',
      flashcards: [
        { q: 'Docker Image vs Container', a: 'Image is a read-only blueprint snapshot; Container is a live running instance with a writable layer.' },
        { q: 'Blue-Green Deployment', a: 'Run new Green version alongside Blue, verify health checks, then switch load balancer traffic instantaneously.' },
        { q: 'Kubernetes Liveness vs Readiness', a: 'Readiness pauses traffic until pod warms up; Liveness restarts a deadlocked container automatically.' },
        { q: 'Terraform State', a: 'Tracks real-world cloud resources mapped to HCL config so plans detect infrastructure drift safely.' }
      ],
      quiz: {
        q: 'A new Kubernetes pod starts, but traffic arrives before its DB pool finishes connecting, causing 502 errors. Which probe fixes this?',
        options: [
          'Configure a Readiness Probe so the Service routes traffic only after /health/ready returns 200',
          'Remove resource memory limits',
          'SSH into the worker node manually'
        ],
        answer: 0,
        why: 'Readiness probes keep the pod out of Service endpoints until dependencies are genuinely ready to serve traffic.'
      },
      coding: {
        title: 'Multi-Stage Production Dockerfile',
        prompt: 'Write a slim multi-stage Dockerfile separating build tools from the minimal runtime image.',
        starter: 'FROM node:20-alpine AS builder\nWORKDIR /app\nCOPY package*.json ./\nRUN npm ci --only=production\nCOPY . .\n\nFROM node:20-alpine\nWORKDIR /app\nUSER node\nCOPY --from=builder /app .\nEXPOSE 8080\nCMD ["node", "server.js"]',
        complexity: 'Shrinks container size ~70% and drops root privileges'
      },
      resume: {
        title: 'Cloud & DevOps Intern — Sample Impact Bullets',
        bullets: [
          'Containerized 6 microservices with multi-stage Docker builds, cutting image size from 920MB to 145MB.',
          'Automated AWS VPC + ECS deployment using Terraform and GitHub Actions with zero-downtime rolling updates.',
          'Configured Prometheus & Grafana alerts lowering mean-time-to-detect (MTTD) production latency spikes to < 2 mins.'
        ]
      }
    },
    networking_cyber: {
      id: 'networking_cyber',
      label: 'Cybersecurity & Networking',
      shortLabel: 'Cybersecurity',
      code: 'SEC',
      tagline: 'OWASP Top 10, TLS, TCP/IP & IAM',
      summary: 'Defend web apps & networks: SQLi/XSS defense, TLS handshakes, Firewalls & SOC triage.',
      skills: ['OWASP Top 10 Defense', 'TCP/IP, DNS & TLS', 'IAM & Least Privilege', 'SIEM & Incident Triage', 'Cryptography Basics'],
      explainer:
        'Cybersecurity & Networking protects systems from unauthorized access while keeping legitimate packets flowing fast. Picture an airport: DNS is the signposting, TLS is armored diplomatic baggage encryption, and Firewalls + IAM act as strict passport control. Security interviews focus heavily on OWASP Top 10 prevention, Least Privilege, and packet-level troubleshooting.',
      flashcards: [
        { q: 'SQL Injection Prevention', a: 'Always use parameterized prepared statements so user input is treated strictly as data, never executable SQL.' },
        { q: 'TLS Handshake Purpose', a: 'Verifies server identity via X.509 certificates and negotiates fast symmetric session keys asymmetrically.' },
        { q: 'Least Privilege Principle', a: 'Grant each user, service, or container only the minimum permissions strictly required for its job.' },
        { q: 'XSS vs CSRF', a: 'XSS injects malicious JS into victim browsers; CSRF tricks an authenticated browser into unwanted state changes.' }
      ],
      quiz: {
        q: 'A login query concatenates `"SELECT * FROM users WHERE email = \'" + email + "\'"`. What vulnerability exists and how do you fix it?',
        options: [
          'SQL Injection — replace string concatenation with parameterized queries / prepared statements',
          'Buffer overflow — increase RAM heap size',
          'DNS spoofing — disable HTTPS'
        ],
        answer: 0,
        why: 'Parameterized queries bind input safely outside the SQL grammar, neutralizing injected quotes or OR 1=1 payloads.'
      },
      coding: {
        title: 'Constant-Time Signature Verification',
        prompt: 'Verify webhook HMAC signatures securely without timing side-channel leaks.',
        starter: 'const crypto = require("crypto");\nfunction verifyWebhook(payload, signature, secret) {\n  const expected = crypto.createHmac("sha256", secret).update(payload).digest();\n  const actual = Buffer.from(signature, "hex");\n  if (expected.length !== actual.length) return false;\n  return crypto.timingSafeEqual(expected, actual);\n}',
        complexity: 'Time O(n) constant-time comparison prevents timing attacks'
      },
      resume: {
        title: 'Cybersecurity Analyst Intern — Sample Impact Bullets',
        bullets: [
          'Audited 15 REST endpoints against OWASP Top 10, remediating IDOR, stored XSS, and missing rate-limit gaps.',
          'Built Python log-correlation scripts parsing SSH/HTTP alerts to cut false-positive SOC triage noise by 32%.',
          'Hardened IAM roles with least-privilege policies and enforced TLS 1.3 + HSTS headers across student portals.'
        ]
      }
    },
    data_aiml: {
      id: 'data_aiml',
      label: 'Data Science & AI/ML',
      shortLabel: 'Data & AI/ML',
      code: 'AI',
      tagline: 'SQL, Python, ML Models & RAG/LLM',
      summary: 'Master Pandas, window SQL, model evaluation, embeddings & production LLM RAG.',
      skills: ['Python & Pandas / NumPy', 'Advanced SQL Analytics', 'Scikit-Learn & XGBoost', 'LLM Prompting & RAG', 'Precision / Recall Eval'],
      explainer:
        'Data Science & AI/ML turns raw logs, tables, and text into accurate predictions and intelligent assistants. You clean messy data, engineer predictive features, evaluate precision vs recall honestly without leakage, and connect LLMs to trusted vector databases via RAG. Employers test SQL window functions just as deeply as neural concepts.',
      flashcards: [
        { q: 'Data Leakage', a: 'Using future or test-set statistics (like scaling before train/test split) which inflates eval scores falsely.' },
        { q: 'Precision vs Recall', a: 'Precision = accuracy among positive predictions; Recall = fraction of actual positives successfully caught.' },
        { q: 'RAG (Retrieval-Augmented Gen)', a: 'Fetches verified top-K documents via vector similarity and injects them into LLM context to stop hallucinations.' },
        { q: 'SQL Window Function', a: 'ROW_NUMBER() / RANK() OVER (PARTITION BY ...) computes aggregates per group without collapsing rows.' }
      ],
      quiz: {
        q: 'In fraud detection (0.2% positive cases), a dummy model predicting "Not Fraud" achieves 99.8% accuracy. Which metrics actually matter?',
        options: [
          'Precision, Recall, F1-Score, and PR-AUC (Precision-Recall Curve)',
          'Raw Accuracy only',
          'Number of CSV columns'
        ],
        answer: 0,
        why: 'On heavily imbalanced classes, accuracy is misleading; Precision-Recall metrics measure real fraud detection quality.'
      },
      coding: {
        title: 'Top-2 Salaries per Department (SQL Window)',
        prompt: 'Write a clean SQL query returning the top 2 earners per department using DENSE_RANK().',
        starter: 'WITH ranked AS (\n  SELECT name, department, salary,\n         DENSE_RANK() OVER (PARTITION BY department ORDER BY salary DESC) AS rnk\n  FROM employees\n)\nSELECT name, department, salary\nFROM ranked\nWHERE rnk <= 2;',
        complexity: 'Time O(N log N) single window pass without self-joins'
      },
      resume: {
        title: 'Data / AI-ML Intern — Sample Impact Bullets',
        bullets: [
          'Engineered an XGBoost churn model improving Recall by 19% using balanced SMOTE sampling and strict CV folds.',
          'Built a semantic RAG Q&A assistant over 1,500 PDFs using embeddings + cosine search, cutting lookup time by 60%.',
          'Wrote optimized PostgreSQL window queries powering executive cohort retention dashboards.'
        ]
      }
    },
    testing_qa: {
      id: 'testing_qa',
      label: 'QA & Automation Engineer',
      shortLabel: 'Testing / QA',
      code: 'QA',
      tagline: 'Playwright, Selenium, API & CI QA',
      summary: 'Design test pyramids, Playwright E2E suites, contract testing & zero-flake CI runs.',
      skills: ['Playwright / Cypress / Selenium', 'REST API Contract Testing', 'Test Pyramid Strategy', 'Postman & Newman CI', 'Bug Triage & Regression'],
      explainer:
        'QA & Automation Engineers guarantee software works reliably for every student and customer before code ships. Instead of clicking manually for hours, you build fast unit/API checks and resilient end-to-end Playwright scripts inside CI pipelines. Top QA candidates understand boundary-value testing, wait conditions without sleep(), and clear bug reproduction.',
      flashcards: [
        { q: 'Testing Pyramid', a: 'Many fast Unit tests at base, solid API/Integration tests in middle, fewer focused E2E browser tests at top.' },
        { q: 'Flaky Test Fix', a: 'Never use fixed sleep(3000); wait explicitly for deterministic network/DOM assertions and isolate test data.' },
        { q: 'Boundary Value Analysis', a: 'Bugs hide at edges (0, 1, max, max+1); testing edges catches off-by-one defects immediately.' },
        { q: 'Smoke vs Regression', a: 'Smoke checks critical build sanity in minutes; Regression verifies existing features didn’t break after changes.' }
      ],
      quiz: {
        q: 'Your Playwright E2E suite passes locally but randomly fails in CI with ElementNotVisible. What is the clean engineering fix?',
        options: [
          'Use Playwright auto-waiting locators (getByRole / expect().toBeVisible()) and isolated per-test data instead of fixed sleeps',
          'Add waitForTimeout(10000) everywhere',
          'Delete the failing test'
        ],
        answer: 0,
        why: 'Condition-based web-first assertions adapt dynamically to CI machine speed and eliminate race-condition flakiness.'
      },
      coding: {
        title: 'Playwright Zero-Flake Checkout Test',
        prompt: 'Write a resilient E2E assertion verifying login and item checkout using semantic locators.',
        starter: 'test("student registers and completes course selection", async ({ page }) => {\n  await page.goto("https://itcrack.local");\n  await page.getByLabel("Full Name").fill("Aarav Sharma");\n  await page.getByRole("button", { name: "REGISTER" }).click();\n  await expect(page.getByText("ITCrack AI")).toBeVisible();\n});',
        complexity: 'Deterministic semantic locators • Zero hardcoded sleeps'
      },
      resume: {
        title: 'QA Automation Intern — Sample Impact Bullets',
        bullets: [
          'Automated 85+ end-to-end Playwright user flows and REST API assertions in GitHub Actions, cutting manual QA by 70%.',
          'Eliminated CI test flakiness by replacing static sleeps with web-first assertions and seeded API test fixtures.',
          'Identified 40+ edge-case validation and concurrency defects prior to release using Boundary Value Analysis.'
        ]
      }
    }
  };

  const TIMELINES = [
    { id: '2w', label: '2 Weeks Crash', items: ['Pick 1 primary career track & polish top 2 projects', 'Practice 60s pitch + top 20 aptitude shortcuts', 'Finish 15 high-frequency DSA/domain problems + 2 mock interviews'] },
    { id: '1m', label: '1 Month Balanced', items: ['Weeks 1-2: Core language, DB indexing & 25 pattern problems', 'Week 3: System design basics + resume quantification audit', 'Week 4: Timed coding + 4 full mock & peer sessions'] },
    { id: '3m', label: '3 Months Deep', items: ['Month 1: Complete DSA / domain mastery & capstone deployment', 'Month 2: Cloud/DevOps + production performance optimization', 'Month 3: Company-specific mock sprints + behavioral STAR mastery'] }
  ];

  const COMPANIES = {
    faang: 'FAANG / Big Tech: Emphasize O(n) / O(log n) optimality, edge cases, and crisp distributed-system scale trade-offs.',
    startup: 'Product Startups: Emphasize shipping speed, end-to-end ownership, clean REST APIs, and pragmatic architecture.',
    service: 'Service / Enterprise: Emphasize SQL joins, OOP clarity, SDLC fundamentals, steady communication, and Salesforce/Java basics.'
  };

  const APTITUDE_QUESTIONS = [
    {
      q: 'A train 180m long passes a platform 220m long in 20 seconds. What is its speed in km/h?',
      options: ['60 km/h', '72 km/h', '54 km/h'],
      answer: 1,
      why: 'Total distance = 180 + 220 = 400m. Speed = 400 / 20 = 20 m/s = 20 * 18/5 = 72 km/h.'
    },
    {
      q: 'If 8 developers build a module in 15 days, how many days will 12 developers take at the same pace?',
      options: ['10 days', '12 days', '8 days'],
      answer: 0,
      why: 'Total work = 8 * 15 = 120 dev-days. 120 / 12 = 10 days.'
    },
    {
      q: 'An API latency drops from 250ms to 150ms. What is the percentage reduction?',
      options: ['35%', '40%', '60%'],
      answer: 1,
      why: '(250 - 150) / 250 = 100 / 250 = 40% reduction.'
    },
    {
      q: 'Two fair dice are thrown. What is the probability their sum equals 7?',
      options: ['1/6', '1/12', '5/36'],
      answer: 0,
      why: '6 favorable outcomes ((1,6),(2,5),(3,4),(4,3),(5,2),(6,1)) out of 36 = 1/6.'
    }
  ];

  const PEER_PROMPTS = [
    'Tell me about a tough production bug you traced from symptom to root cause.',
    'Explain how you would scale a URL shortener to 10M daily clicks.',
    'Compare REST, GraphQL, and gRPC — when do you choose each?',
    'Describe a time you disagreed with a teammate’s architecture decision and how you resolved it.',
    'Walk through what happens from typing https://itcrack.ai to seeing pixels on screen.'
  ];

  const DEFAULT_CHECKLIST = [
    { id: 'c1', text: 'Complete Student Profile (Age, Course, College, Private Phone, Location)', done: false },
    { id: 'c2', text: 'Practice 60-second Intro Pitch in Round 1', done: false },
    { id: 'c3', text: 'Score 3/4+ on Quantitative Aptitude Sprint (Round 2)', done: false },
    { id: 'c4', text: 'Master 4 Flashcards + Scenario Quiz in your Course Track', done: false },
    { id: 'c5', text: 'Solve 1 Coding/SQL Sandbox Problem with Big-O Analysis', done: false },
    { id: 'c6', text: 'Save a Mock Interview Scorecard & Export Readiness PDF', done: false }
  ];

  function todayKey() {
    const d = new Date();
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  function daysBetween(dayStrA, dayStrB) {
    if (!dayStrA || !dayStrB) return 999;
    const a = new Date(dayStrA + 'T00:00:00Z');
    const b = new Date(dayStrB + 'T00:00:00Z');
    return Math.round((b - a) / 86400000);
  }

  function escapeHtml(str) {
    return String(str == null ? '' : str)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function createEmptyUserRecord(name, email, domainId) {
    const cleanEmail = (email || '').trim().toLowerCase();
    const cleanName = (name || '').trim() || cleanEmail.split('@')[0] || 'Student';
    const domain = DOMAINS[domainId] ? domainId : 'frontend';
    return {
      profile: {
        name: cleanName,
        email: cleanEmail,
        age: '',
        course: '',
        college: '',
        phone: '',
        location: '',
        gradYear: '2026',
        careerGoal: `Crack ${DOMAINS[domain].label} roles`,
        skills: DOMAINS[domain].skills.slice(0, 3).join(', '),
        privacyAccepted: true
      },
      domain: domain,
      timeline: '1m',
      company: 'product',
      theme: 'dark',
      streak: {
        days: 1,
        best: 1,
        lastActiveDay: todayKey(),
        joinedAt: new Date().toISOString()
      },
      aptitudeCorrect: 0,
      aptitudeAttempted: 0,
      checklist: DEFAULT_CHECKLIST.map((x) => ({ ...x })),
      scorecards: [],
      peerSessions: []
    };
  }

  function loadAccounts() {
    try {
      const raw = localStorage.getItem(ACCOUNTS_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        if (parsed && typeof parsed === 'object') return parsed;
      }
      // Migrate legacy v1 state if present
      const legacy = localStorage.getItem(LEGACY_STATE_KEY);
      if (legacy) {
        const old = JSON.parse(legacy);
        if (old && old.domain) {
          const email = 'student@itcrack.local';
          const rec = createEmptyUserRecord('Student', email, old.domain);
          rec.streak.days = old.streak || 1;
          rec.aptitudeCorrect = old.aptitudeCorrect || 0;
          rec.aptitudeAttempted = old.aptitudeAttempted || 0;
          rec.scorecards = Array.isArray(old.scorecards) ? old.scorecards : [];
          rec.peerSessions = Array.isArray(old.peerSessions) ? old.peerSessions : [];
          return { [email]: rec };
        }
      }
    } catch (_) {}
    return {};
  }

  function saveAccounts(accounts) {
    localStorage.setItem(ACCOUNTS_KEY, JSON.stringify(accounts));
  }

  function getActiveEmail() {
    return (localStorage.getItem(ACTIVE_EMAIL_KEY) || '').trim().toLowerCase();
  }

  function setActiveEmail(email) {
    if (email) {
      localStorage.setItem(ACTIVE_EMAIL_KEY, email.trim().toLowerCase());
    } else {
      localStorage.removeItem(ACTIVE_EMAIL_KEY);
    }
  }

  let accounts = loadAccounts();
  let activeEmail = getActiveEmail();
  let state = activeEmail && accounts[activeEmail] ? accounts[activeEmail] : null;
  let currentView = 'dashboard';
  let authMode = 'register'; // 'register' | 'login'
  let profileEditMode = false;
  let sidebarCollapsedDesktop = false;

  // Ephemeral UI state
  let aptIndex = 0;
  let aptSelected = null;
  let domainQuizSelected = null;
  let flippedCardIndex = null;
  let peerTimerSec = 120;
  let peerTimerId = null;
  let currentPeerPrompt = PEER_PROMPTS[0];

  function persistUser() {
    if (!state || !state.profile.email) return;
    accounts[state.profile.email] = state;
    saveAccounts(accounts);
  }

  function applyTheme(theme) {
    const html = document.documentElement;
    if (theme === 'light') {
      html.classList.remove('dark');
    } else {
      html.classList.add('dark');
    }
  }

  function isProfileComplete(p) {
    return Boolean(
      p &&
        String(p.age || '').trim() &&
        String(p.course || '').trim() &&
        String(p.college || '').trim() &&
        String(p.phone || '').trim() &&
        String(p.location || '').trim()
    );
  }

  function computeReadinessScore() {
    if (!state) return 0;
    const doneTasks = state.checklist.filter((c) => c.done).length;
    const taskPct = state.checklist.length ? (doneTasks / state.checklist.length) * 35 : 0;
    const aptPct = state.aptitudeAttempted ? (state.aptitudeCorrect / state.aptitudeAttempted) * 25 : 8;
    const mockPct = Math.min(state.scorecards.length * 10, 25);
    const profPct = isProfileComplete(state.profile) ? 15 : 5;
    return Math.min(100, Math.round(taskPct + aptPct + mockPct + profPct));
  }

  function syncStreakModalAndShow(isNewUser) {
    if (!state) return;
    const today = todayKey();
    const diff = daysBetween(state.streak.lastActiveDay, today);
    let headline = `Day ${state.streak.days} Check-In!`;
    let msg = `Keep showing up daily — consistency beats cramming for ${DOMAINS[state.domain].label} offers.`;

    if (isNewUser) {
      state.streak.days = 1;
      state.streak.best = Math.max(state.streak.best || 1, 1);
      state.streak.lastActiveDay = today;
      headline = 'Welcome to Day 1!';
      msg = 'Your ITCrack AI student account is ready. Complete your profile and knock out Day 1 prep!';
    } else if (diff === 1) {
      state.streak.days += 1;
      state.streak.best = Math.max(state.streak.best || 1, state.streak.days);
      state.streak.lastActiveDay = today;
      headline = `Awesome! Day ${state.streak.days} Streak!`;
      msg = `You came back for Day ${state.streak.days}! Your ${DOMAINS[state.domain].shortLabel} momentum is compounding.`;
    } else if (diff > 1) {
      state.streak.days = 1;
      state.streak.lastActiveDay = today;
      headline = 'Welcome Back — Fresh Day 1!';
      msg = 'You restarted your daily streak. Let us rebuild momentum one round at a time.';
    } else {
      headline = `Day ${state.streak.days} Active Streak`;
    }
    persistUser();

    document.getElementById('streakBadgeBig').textContent = `D${state.streak.days}`;
    document.getElementById('streakSubPill').textContent = `DAY ${state.streak.days} STREAK • BEST ${state.streak.best}`;
    document.getElementById('streakHeadline').textContent = headline;
    document.getElementById('streakEncouragement').textContent = msg;

    const grid = document.getElementById('streakSevenGrid');
    grid.innerHTML = Array.from({ length: 7 }, (_, i) => {
      const dayNum = i + 1;
      const lit = dayNum <= Math.min(7, state.streak.days);
      return `<div class="py-2 rounded-xl text-xs font-bold border ${
        lit
          ? 'bg-amber-400/20 text-amber-400 border-amber-400/60'
          : 'bg-slate-100 dark:bg-slateSurface text-slate-400 border-slate-200 dark:border-slate-700'
      }">D${dayNum}</div>`;
    }).join('');

    const goProfBtn = document.getElementById('btnStreakGoProfile');
    if (!isProfileComplete(state.profile)) {
      goProfBtn.classList.remove('hidden');
    } else {
      goProfBtn.classList.add('hidden');
    }

    document.getElementById('streakModal').classList.remove('hidden');
  }

  function sendBrowserNotification() {
    if (!state) return;
    const msg = `ITCrack AI Day ${state.streak.days} Streak! Ready to practice ${DOMAINS[state.domain].shortLabel}?`;
    if (!('Notification' in window)) {
      alert(msg);
      return;
    }
    if (Notification.permission === 'granted') {
      new Notification('ITCrack AI Daily Reminder', { body: msg });
    } else if (Notification.permission !== 'denied') {
      Notification.requestPermission().then((perm) => {
        if (perm === 'granted') {
          new Notification('ITCrack AI Daily Reminder', { body: msg });
        } else {
          alert(msg);
        }
      });
    } else {
      alert(msg);
    }
  }

  function openMobileDrawer() {
    document.getElementById('leftSidebar').classList.remove('-translate-x-full');
    document.getElementById('drawerBackdrop').classList.remove('hidden');
  }

  function closeMobileDrawer() {
    document.getElementById('leftSidebar').classList.add('-translate-x-full');
    document.getElementById('drawerBackdrop').classList.add('hidden');
  }

  function updateShellChrome() {
    if (!state) return;
    const domain = DOMAINS[state.domain];
    const initials = (state.profile.name || 'S')
      .split(/\s+/)
      .map((w) => w[0] || '')
      .join('')
      .slice(0, 2)
      .toUpperCase();

    document.getElementById('headerAvatarCircle').textContent = initials || 'S';
    document.getElementById('drawerAvatar').textContent = initials || 'S';
    document.getElementById('headerStreakLabel').textContent = `D${state.streak.days}`;
    document.getElementById('badgeDrawerStreak').textContent = `D${state.streak.days}`;
    document.getElementById('headerCourseBadge').textContent = domain.label;
    document.getElementById('drawerUserName').textContent = state.profile.name || 'Student';
    document.getElementById('drawerUserSub').textContent = state.profile.college
      ? `${state.profile.course || domain.shortLabel} • ${state.profile.college}`
      : `${domain.shortLabel} • Tap to complete profile`;

    const doneCount = state.checklist.filter((c) => c.done).length;
    document.getElementById('badgeDashTasks').textContent = `${doneCount}/${state.checklist.length}`;
    document.getElementById('badgeProfileStatus').textContent = isProfileComplete(state.profile) ? 'Verified' : 'Setup';
    document.getElementById('badgeAptScore').textContent = `${state.aptitudeCorrect}/${state.aptitudeAttempted}`;
    document.getElementById('badgeScorecards').textContent = String(state.scorecards.length);
    document.getElementById('badgePeerCount').textContent = String(state.peerSessions.length);

    // Highlight active drawer item
    document.querySelectorAll('[data-nav]').forEach((btn) => {
      btn.classList.toggle('active', btn.dataset.nav === currentView);
    });

    // Populate 9 career courses in Gmail-style left sidebar
    const courseListEl = document.getElementById('drawerCourseList');
    courseListEl.innerHTML = Object.values(DOMAINS)
      .map(
        (d) => `<button data-pick-course="${d.id}" class="drawer-item w-full ${state.domain === d.id ? 'active' : ''}">
          <span class="truncate">${escapeHtml(d.label)}</span>
          <span class="drawer-badge">${escapeHtml(d.code)}</span>
        </button>`
      )
      .join('');

    courseListEl.querySelectorAll('[data-pick-course]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.domain = btn.dataset.pickCourse;
        flippedCardIndex = null;
        domainQuizSelected = null;
        persistUser();
        if (window.innerWidth < 1024) closeMobileDrawer();
        updateShellChrome();
        renderCurrentView();
        renderTutorChips();
      });
    });

    applyTheme(state.theme);
  }

  function showAuthGate() {
    document.getElementById('appShell').classList.add('hidden');
    document.getElementById('authGate').classList.remove('hidden');
    const sel = document.getElementById('authCourseSelect');
    sel.innerHTML = Object.values(DOMAINS)
      .map((d) => `<option value="${d.id}">${escapeHtml(d.label)} — ${escapeHtml(d.tagline)}</option>`)
      .join('');
    renderAuthMode();
  }

  function showAppShell(isNewUser = false, showStreak = true) {
    document.getElementById('authGate').classList.add('hidden');
    document.getElementById('appShell').classList.remove('hidden');
    updateShellChrome();
    renderCurrentView();
    renderTutorChips();
    updateTutorModeLabel();
    if (showStreak) {
      syncStreakModalAndShow(isNewUser);
    }
  }

  function renderAuthMode() {
    const isReg = authMode === 'register';
    document.getElementById('authFormTitle').textContent = isReg ? 'Create Student Account' : 'Welcome Back — Student Log In';
    document.getElementById('authFormSub').textContent = isReg
      ? 'Register to save your career roadmap, daily Duolingo-style study streak, and profile.'
      : 'Enter your registered student email to restore your saved profile, courses, and streak.';
    document.getElementById('authNameWrap').classList.toggle('hidden', !isReg);
    document.getElementById('authQuickCourseWrap').classList.toggle('hidden', !isReg);
    document.getElementById('authPrivacyRow').classList.toggle('hidden', !isReg);
    document.getElementById('btnAuthSubmit').textContent = isReg ? 'REGISTER' : 'LOG IN';
    document.getElementById('authSwitchPrompt').textContent = isReg ? 'Already have an account?' : 'New student here?';
    document.getElementById('btnToggleAuthMode').textContent = isReg ? 'Log in' : 'Register';
  }

  function navigate(view) {
    currentView = view;
    if (view !== 'profile') profileEditMode = false;
    if (window.innerWidth < 1024) closeMobileDrawer();
    updateShellChrome();
    renderCurrentView();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  function renderCurrentView() {
    const main = document.getElementById('appContent');
    if (!state) return;
    if (currentView === 'dashboard') renderDashboard(main);
    else if (currentView === 'profile') renderProfile(main);
    else if (currentView === 'round1') renderRound1(main);
    else if (currentView === 'round2') renderRound2(main);
    else if (currentView === 'round3') renderRound3(main);
    else if (currentView === 'round4') renderRound4(main);
    else if (currentView === 'round5') renderRound5(main);
    else if (currentView === 'peer') renderPeerBoard(main);
  }

  function renderDashboard(main) {
    const domain = DOMAINS[state.domain];
    const readiness = computeReadinessScore();
    const doneTasks = state.checklist.filter((c) => c.done).length;
    const timelineObj = TIMELINES.find((t) => t.id === state.timeline) || TIMELINES[1];
    const profComplete = isProfileComplete(state.profile);

    main.innerHTML = `
      <!-- 1. Hero Career Launchpad Banner -->
      <section class="rounded-3xl bg-gradient-to-br from-slate-900 via-indigo-950 to-cyan-950 text-white p-6 sm:p-7 border border-cyan-500/30 shadow-lg flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div class="space-y-2 max-w-xl">
          <div class="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-cyan-400/15 text-cyan-300 text-xs font-bold tracking-wide">
            DAY ${state.streak.days} STREAK • ${escapeHtml(domain.label.toUpperCase())} TRACK
          </div>
          <h1 class="font-display font-bold text-2xl sm:text-3xl tracking-tight">
            Ready to crack ${escapeHtml(domain.shortLabel)}, ${escapeHtml(state.profile.name.split(' ')[0])}?
          </h1>
          <p class="text-sm text-slate-300 leading-relaxed">
            ${escapeHtml(domain.summary)}
          </p>
          <div class="flex flex-wrap gap-2 pt-2">
            <button id="dashStartMock" class="px-4 py-2 rounded-xl bg-cyan-400 text-slate-950 font-display font-bold text-xs hover:bg-cyan-300 transition">Start AI Mock Interview</button>
            <button id="dashGoTech" class="px-4 py-2 rounded-xl bg-white/10 text-white font-semibold text-xs border border-white/20 hover:bg-white/20 transition">Open Tech Academy</button>
            <button id="dashExportPdf" class="px-4 py-2 rounded-xl bg-emerald-400/20 text-emerald-200 font-semibold text-xs border border-emerald-400/40 hover:bg-emerald-400/30 transition">Export PDF Report</button>
          </div>
        </div>
        <div class="shrink-0 bg-white/10 backdrop-blur rounded-2xl p-4 border border-white/15 text-center min-w-[155px]">
          <div class="text-xs uppercase tracking-wider text-cyan-200 font-semibold">Readiness</div>
          <div class="font-display font-extrabold text-4xl mt-1 text-cyan-300">${readiness}%</div>
          <div class="text-xs text-slate-300 mt-1">${doneTasks}/${state.checklist.length} Daily Tasks</div>
        </div>
      </section>

      <!-- 2. Student Profile Strip Banner -->
      <section class="glass-card flex flex-col sm:flex-row sm:items-center justify-between gap-4 border-l-4 ${
        profComplete ? 'border-l-emerald-500' : 'border-l-amber-400'
      }">
        <div>
          <div class="flex items-center gap-2">
            <span class="font-display font-bold text-base">${escapeHtml(state.profile.name)}</span>
            <span class="px-2 py-0.5 rounded-full text-[11px] font-bold ${
              profComplete ? 'bg-emerald-500/15 text-emerald-500' : 'bg-amber-400/20 text-amber-500'
            }">${profComplete ? 'Profile Complete' : 'Complete Your Profile'}</span>
          </div>
          <p class="text-xs text-slate-500 dark:text-slate-400 mt-1">
            ${
              profComplete
                ? `${escapeHtml(state.profile.course)} • ${escapeHtml(state.profile.college)} • ${escapeHtml(state.profile.location)}`
                : 'Add your Age, Course, College Name, Private Phone Number & Location on your dedicated Student Profile page.'
            }
          </p>
        </div>
        <button id="dashOpenProfileBtn" class="shrink-0 px-4 py-2.5 rounded-xl bg-slate-900 dark:bg-slateSurface text-white dark:text-cyan-300 text-xs font-bold border border-slate-700 hover:border-cyan-400 transition">
          ${profComplete ? 'View / Edit Profile' : 'Setup Student Profile'} &rarr;
        </button>
      </section>

      <!-- 3. "What Do You Want to Become?" 9-Track Career Grid -->
      <section class="space-y-3">
        <div class="flex flex-col sm:flex-row sm:items-end justify-between gap-2">
          <div>
            <h2 class="font-display font-bold text-xl">What Do You Want to Become?</h2>
            <p class="text-xs text-slate-500 dark:text-slate-400">Pick your target IT career course to tailor Tech Academy, Coding Sandbox, Resume &amp; AI Tutor.</p>
          </div>
          <span class="text-xs font-semibold text-cyan-500">9 Career Tracks Available</span>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
          ${Object.values(DOMAINS)
            .map((d) => {
              const active = state.domain === d.id;
              return `<button data-card-domain="${d.id}" class="text-left p-4 rounded-2xl border transition ${
                active
                  ? 'bg-cyan-500/10 border-cyan-400 ring-2 ring-cyan-400/30'
                  : 'bg-white dark:bg-slateCard border-slate-200 dark:border-slate-800 hover:border-cyan-400/60'
              }">
                <div class="flex items-center justify-between mb-2">
                  <span class="px-2 py-0.5 rounded-lg text-[11px] font-mono font-bold ${
                    active ? 'bg-cyan-500 text-slate-950' : 'bg-slate-100 dark:bg-slateSurface text-slate-500 dark:text-slate-300'
                  }">${escapeHtml(d.code)}</span>
                  ${active ? '<span class="text-[11px] font-bold text-cyan-500">ACTIVE</span>' : ''}
                </div>
                <div class="font-display font-bold text-sm">${escapeHtml(d.label)}</div>
                <div class="text-xs text-slate-500 dark:text-slate-400 mt-1 line-clamp-2">${escapeHtml(d.tagline)}</div>
              </button>`;
            })
            .join('')}
        </div>
      </section>

      <!-- 4. Interview Prep Workspace Bento Grid -->
      <section class="space-y-3">
        <h2 class="font-display font-bold text-xl">Interview Prep Workspace</h2>
        <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
          <button data-go-round="round1" class="glass-card text-left hover:border-cyan-400 transition">
            <div class="text-xs font-bold text-cyan-500">ROUND 1</div>
            <div class="font-display font-bold text-base mt-1">Communication Skill</div>
            <p class="text-xs text-slate-500 dark:text-slate-400 mt-1">60-sec intro pitch &amp; STAR storytelling formula.</p>
          </button>
          <button data-go-round="round2" class="glass-card text-left hover:border-cyan-400 transition">
            <div class="text-xs font-bold text-amber-500">ROUND 2</div>
            <div class="font-display font-bold text-base mt-1">Quantitative Aptitude</div>
            <p class="text-xs text-slate-500 dark:text-slate-400 mt-1">Score: ${state.aptitudeCorrect}/${state.aptitudeAttempted} timed sprint.</p>
          </button>
          <button data-go-round="round3" class="glass-card text-left hover:border-cyan-400 transition">
            <div class="text-xs font-bold text-indigo-400">ROUND 3</div>
            <div class="font-display font-bold text-base mt-1">${escapeHtml(domain.shortLabel)} Academy</div>
            <p class="text-xs text-slate-500 dark:text-slate-400 mt-1">Flashcards, 4-line explainer &amp; scenario quiz.</p>
          </button>
          <button data-go-round="round4" class="glass-card text-left hover:border-cyan-400 transition">
            <div class="text-xs font-bold text-emerald-500">ROUND 4</div>
            <div class="font-display font-bold text-base mt-1">Coding &amp; SQL Sandbox</div>
            <p class="text-xs text-slate-500 dark:text-slate-400 mt-1">Solve ${escapeHtml(domain.shortLabel)} coding + Big-O notes.</p>
          </button>
          <button data-go-round="round5" class="glass-card text-left hover:border-cyan-400 transition">
            <div class="text-xs font-bold text-rose-400">ROUND 5</div>
            <div class="font-display font-bold text-base mt-1">AI Mock &amp; Resume</div>
            <p class="text-xs text-slate-500 dark:text-slate-400 mt-1">${state.scorecards.length} saved mock scorecards.</p>
          </button>
          <button data-go-round="peer" class="glass-card text-left hover:border-cyan-400 transition">
            <div class="text-xs font-bold text-violet-400">PEER HUB</div>
            <div class="font-display font-bold text-base mt-1">Mock Calendar &amp; Timer</div>
            <p class="text-xs text-slate-500 dark:text-slate-400 mt-1">${state.peerSessions.length} scheduled peer practice slots.</p>
          </button>
        </div>
      </section>

      <!-- 5. Study Timeline + Company Style + Daily Checklist -->
      <section class="grid grid-cols-1 lg:grid-cols-12 gap-4">
        <div class="lg:col-span-6 glass-card space-y-4">
          <div class="font-display font-bold text-base">Study Sprint &amp; Company Strategy</div>
          <div class="flex flex-wrap gap-1.5">
            ${TIMELINES.map(
              (t) => `<button data-timeline="${t.id}" class="pill-btn ${state.timeline === t.id ? 'active' : ''}">${t.label}</button>`
            ).join('')}
          </div>
          <ul class="space-y-1.5 text-xs text-slate-600 dark:text-slate-300 list-disc pl-4">
            ${timelineObj.items.map((item) => `<li>${escapeHtml(item)}</li>`).join('')}
          </ul>
          <div class="pt-2 border-t border-slate-200 dark:border-slate-800 space-y-2">
            <div class="text-xs font-bold uppercase tracking-wider text-slate-400">Target Company Style</div>
            <div class="flex flex-wrap gap-1.5">
              ${[
                ['faang', 'FAANG / Big Tech'],
                ['startup', 'Product Startup'],
                ['service', 'Service / CRM']
              ]
                .map(
                  ([k, lbl]) =>
                    `<button data-company="${k}" class="pill-btn ${state.company === k ? 'active' : ''}">${lbl}</button>`
                )
                .join('')}
            </div>
            <p class="text-xs text-slate-500 dark:text-slate-400">${escapeHtml(COMPANIES[state.company] || COMPANIES.startup)}</p>
          </div>
        </div>

        <div class="lg:col-span-6 glass-card space-y-3">
          <div class="flex items-center justify-between">
            <span class="font-display font-bold text-base">Daily Prep Checklist</span>
            <span class="text-xs font-bold text-cyan-500">${doneTasks}/${state.checklist.length}</span>
          </div>
          <div class="space-y-2">
            ${state.checklist
              .map(
                (item) => `<label class="flex items-start gap-2.5 p-2 rounded-xl hover:bg-slate-100 dark:hover:bg-slateSurface cursor-pointer text-xs">
                  <input type="checkbox" data-check-id="${item.id}" ${item.done ? 'checked' : ''} class="mt-0.5 accent-cyan-500" />
                  <span class="${item.done ? 'line-through text-slate-400' : ''}">${escapeHtml(item.text)}</span>
                </label>`
              )
              .join('')}
          </div>
          <form id="customTaskForm" class="flex gap-2 pt-1">
            <input id="customTaskInput" type="text" placeholder="Add personal study goal..." class="flex-1 px-3 py-2 rounded-xl text-xs bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            <button type="submit" class="px-3 py-2 rounded-xl text-xs font-bold bg-cyan-500 text-slate-950">Add</button>
          </form>
        </div>
      </section>
    `;

    document.getElementById('dashStartMock').addEventListener('click', () => navigate('round5'));
    document.getElementById('dashGoTech').addEventListener('click', () => navigate('round3'));
    document.getElementById('dashExportPdf').addEventListener('click', exportSummaryPdf);
    document.getElementById('dashOpenProfileBtn').addEventListener('click', () => navigate('profile'));

    main.querySelectorAll('[data-card-domain]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.domain = btn.dataset.cardDomain;
        flippedCardIndex = null;
        domainQuizSelected = null;
        persistUser();
        updateShellChrome();
        renderCurrentView();
        renderTutorChips();
      });
    });

    main.querySelectorAll('[data-go-round]').forEach((btn) => {
      btn.addEventListener('click', () => navigate(btn.dataset.goRound));
    });

    main.querySelectorAll('[data-timeline]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.timeline = btn.dataset.timeline;
        persistUser();
        renderCurrentView();
      });
    });

    main.querySelectorAll('[data-company]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.company = btn.dataset.company;
        persistUser();
        renderCurrentView();
      });
    });

    main.querySelectorAll('[data-check-id]').forEach((cb) => {
      cb.addEventListener('change', () => {
        const target = state.checklist.find((x) => x.id === cb.dataset.checkId);
        if (target) {
          target.done = cb.checked;
          persistUser();
          updateShellChrome();
          renderCurrentView();
        }
      });
    });

    document.getElementById('customTaskForm').addEventListener('submit', (e) => {
      e.preventDefault();
      const inp = document.getElementById('customTaskInput');
      const txt = inp.value.trim();
      if (!txt) return;
      state.checklist.push({ id: 'u_' + Date.now(), text: txt, done: false });
      inp.value = '';
      persistUser();
      updateShellChrome();
      renderCurrentView();
    });
  }

  function renderProfile(main) {
    const p = state.profile;
    const domain = DOMAINS[state.domain];
    const readiness = computeReadinessScore();
    const profComplete = isProfileComplete(p);
    const initials = (p.name || 'S')
      .split(/\s+/)
      .map((w) => w[0] || '')
      .join('')
      .slice(0, 2)
      .toUpperCase();

    main.innerHTML = `
      <!-- Top Bar: Back + Streak Badge ONLY (NO sign out at top right) -->
      <div class="flex items-center justify-between">
        <button id="profBackDash" class="px-3 py-2 rounded-xl text-xs font-bold border border-slate-300 dark:border-slate-700 hover:border-cyan-400 transition">
          &larr; Back to Dashboard
        </button>
        <div class="flex items-center gap-2">
          <span class="px-3 py-1 rounded-full bg-amber-400/15 text-amber-500 text-xs font-bold">Day ${state.streak.days} Streak</span>
          <span class="px-3 py-1 rounded-full ${
            profComplete ? 'bg-emerald-500/15 text-emerald-500' : 'bg-amber-500/15 text-amber-500'
          } text-xs font-bold">${profComplete ? 'Profile Verified' : 'Needs Details'}</span>
        </div>
      </div>

      <!-- Student Identity Hero Card -->
      <section class="glass-card flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div class="flex items-center gap-4">
          <div class="w-16 h-16 rounded-2xl bg-gradient-to-br from-cyan-400 to-indigo-500 text-slate-950 font-display font-extrabold text-2xl flex items-center justify-center shrink-0">
            ${escapeHtml(initials)}
          </div>
          <div>
            <h1 class="font-display font-bold text-2xl">${escapeHtml(p.name)}</h1>
            <p class="text-xs text-slate-500 dark:text-slate-400">${escapeHtml(p.email)}</p>
            <p class="text-xs font-semibold text-cyan-500 mt-1">${escapeHtml(domain.label)} • ${escapeHtml(p.college || 'Add your college name')}</p>
          </div>
        </div>
        <div class="flex gap-2">
          <button id="btnProfileToggleMode" class="px-4 py-2.5 rounded-xl text-xs font-bold ${
            profileEditMode ? 'bg-slate-200 dark:bg-slateSurface' : 'bg-cyan-500 text-slate-950'
          }">
            ${profileEditMode ? 'Cancel Edit (View Mode)' : 'Edit Student Profile'}
          </button>
        </div>
      </section>

      <!-- Study Metrics Strip -->
      <section class="grid grid-cols-2 sm:grid-cols-4 gap-3">
        <div class="glass-card text-center py-3">
          <div class="text-[11px] uppercase text-slate-400 font-bold">Readiness</div>
          <div class="font-display font-bold text-2xl text-cyan-400 mt-0.5">${readiness}%</div>
        </div>
        <div class="glass-card text-center py-3">
          <div class="text-[11px] uppercase text-slate-400 font-bold">Streak</div>
          <div class="font-display font-bold text-2xl text-amber-400 mt-0.5">Day ${state.streak.days}</div>
        </div>
        <div class="glass-card text-center py-3">
          <div class="text-[11px] uppercase text-slate-400 font-bold">Aptitude</div>
          <div class="font-display font-bold text-2xl text-emerald-400 mt-0.5">${state.aptitudeCorrect}/${state.aptitudeAttempted}</div>
        </div>
        <div class="glass-card text-center py-3">
          <div class="text-[11px] uppercase text-slate-400 font-bold">Mocks</div>
          <div class="font-display font-bold text-2xl text-indigo-400 mt-0.5">${state.scorecards.length}</div>
        </div>
      </section>

      ${
        profileEditMode
          ? `
        <!-- Edit & Submit Student Details Form -->
        <form id="profileEditForm" class="glass-card space-y-4">
          <div class="flex items-center justify-between border-b border-slate-200 dark:border-slate-800 pb-3">
            <div>
              <h2 class="font-display font-bold text-lg">Edit Student Information</h2>
              <p class="text-xs text-slate-500 dark:text-slate-400">Your personal fields stay strictly private inside your student account.</p>
            </div>
          </div>

          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm">
            <div>
              <label class="block text-xs font-bold mb-1">Full Name *</label>
              <input name="name" required value="${escapeHtml(p.name)}" class="w-full px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            </div>
            <div>
              <label class="block text-xs font-bold mb-1">Target Career Track *</label>
              <select name="domain" class="w-full px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700">
                ${Object.values(DOMAINS)
                  .map((d) => `<option value="${d.id}" ${state.domain === d.id ? 'selected' : ''}>${escapeHtml(d.label)}</option>`)
                  .join('')}
              </select>
            </div>
            <div>
              <label class="block text-xs font-bold mb-1">Age (15–85) *</label>
              <input name="age" type="number" min="15" max="85" required value="${escapeHtml(p.age)}" placeholder="e.g., 21" class="w-full px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            </div>
            <div>
              <label class="block text-xs font-bold mb-1">Graduation Year *</label>
              <input name="gradYear" required value="${escapeHtml(p.gradYear)}" placeholder="e.g., 2026" class="w-full px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            </div>
            <div>
              <label class="block text-xs font-bold mb-1">Course / Degree *</label>
              <input name="course" required value="${escapeHtml(p.course)}" placeholder="e.g., B.Tech CSE / MCA / BCA" class="w-full px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            </div>
            <div>
              <label class="block text-xs font-bold mb-1">College Name *</label>
              <input name="college" required value="${escapeHtml(p.college)}" placeholder="e.g., NIT Trichy / Pune University" class="w-full px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            </div>
            <div>
              <label class="block text-xs font-bold mb-1">Phone Number (Private PII) *</label>
              <input name="phone" type="tel" required value="${escapeHtml(p.phone)}" placeholder="e.g., +91 98XXXXXXXX" class="w-full px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            </div>
            <div>
              <label class="block text-xs font-bold mb-1">City / Location *</label>
              <input name="location" required value="${escapeHtml(p.location)}" placeholder="e.g., Bengaluru, India" class="w-full px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            </div>
            <div class="sm:col-span-2">
              <label class="block text-xs font-bold mb-1">Career Goal / Target Role</label>
              <input name="careerGoal" value="${escapeHtml(p.careerGoal)}" placeholder="e.g., Land a Frontend or Salesforce Developer internship" class="w-full px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            </div>
            <div class="sm:col-span-2">
              <label class="block text-xs font-bold mb-1">Key Technical Skills</label>
              <input name="skills" value="${escapeHtml(p.skills)}" placeholder="React, SQL, Java, Apex, Docker..." class="w-full px-3 py-2.5 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            </div>
          </div>

          <label class="flex items-start gap-2.5 text-xs pt-1">
            <input name="privacyAccepted" type="checkbox" ${p.privacyAccepted ? 'checked' : ''} required class="mt-0.5 accent-cyan-500" />
            <span>I confirm my student profile data obeys ITCrack AI's Privacy &amp; Security Policy (private student workspace only).</span>
          </label>

          <div class="flex justify-end gap-2 pt-2">
            <button type="button" id="btnCancelProfEdit" class="px-4 py-2.5 rounded-xl text-xs font-semibold border border-slate-300 dark:border-slate-700">Cancel</button>
            <button type="submit" class="px-5 py-2.5 rounded-xl text-xs font-bold bg-cyan-500 text-slate-950 hover:bg-cyan-400">Submit &amp; Save Profile</button>
          </div>
        </form>
      `
          : `
        <!-- View Mode Structured Student Details -->
        <section class="glass-card space-y-4">
          <div class="flex items-center justify-between border-b border-slate-200 dark:border-slate-800 pb-3">
            <h2 class="font-display font-bold text-lg">Academic &amp; Personal Profile</h2>
            <button id="btnInlineEditProf" class="text-xs font-bold text-cyan-500 hover:underline">Edit Details</button>
          </div>
          <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 text-sm">
            <div class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface">
              <div class="text-[11px] uppercase text-slate-400 font-bold">Age</div>
              <div class="font-semibold mt-0.5">${escapeHtml(p.age || 'Not set')}</div>
            </div>
            <div class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface">
              <div class="text-[11px] uppercase text-slate-400 font-bold">Course / Degree</div>
              <div class="font-semibold mt-0.5">${escapeHtml(p.course || 'Not set')}</div>
            </div>
            <div class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface">
              <div class="text-[11px] uppercase text-slate-400 font-bold">College Name</div>
              <div class="font-semibold mt-0.5">${escapeHtml(p.college || 'Not set')}</div>
            </div>
            <div class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface">
              <div class="text-[11px] uppercase text-slate-400 font-bold">Phone Number (Private)</div>
              <div class="font-semibold mt-0.5">${escapeHtml(p.phone || 'Not set')}</div>
            </div>
            <div class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface">
              <div class="text-[11px] uppercase text-slate-400 font-bold">Location</div>
              <div class="font-semibold mt-0.5">${escapeHtml(p.location || 'Not set')}</div>
            </div>
            <div class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface">
              <div class="text-[11px] uppercase text-slate-400 font-bold">Graduation Year</div>
              <div class="font-semibold mt-0.5">${escapeHtml(p.gradYear || '2026')}</div>
            </div>
            <div class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface sm:col-span-2 lg:col-span-3">
              <div class="text-[11px] uppercase text-slate-400 font-bold">Career Goal &amp; Target Track</div>
              <div class="font-semibold mt-0.5">${escapeHtml(domain.label)} — ${escapeHtml(p.careerGoal || 'Crack IT interviews')}</div>
            </div>
            <div class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface sm:col-span-2 lg:col-span-3">
              <div class="text-[11px] uppercase text-slate-400 font-bold">Technical Skills</div>
              <div class="font-semibold mt-0.5">${escapeHtml(p.skills || domain.skills.join(', '))}</div>
            </div>
          </div>
        </section>
      `
      }

      <!-- Student Security & Privacy Guarantee Card -->
      <section class="glass-card border-emerald-500/40 bg-emerald-500/5 space-y-2">
        <div class="flex items-center justify-between gap-2">
          <div class="font-display font-bold text-base text-emerald-500">Student Security &amp; Privacy Guarantee</div>
          <button id="btnOpenPrivacyFromProfile" class="text-xs font-bold text-emerald-400 underline">Read Full Policy</button>
        </div>
        <p class="text-xs text-slate-500 dark:text-slate-300 leading-relaxed">
          Your Phone Number, Age, College Name, and Location are encrypted in your local browser workspace and never shared with external trackers, peers, or advertisers.
        </p>
      </section>

      <!-- Log Out Card strictly at the VERY BOTTOM below everything -->
      <section class="glass-card border-rose-500/40 bg-rose-500/5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <div class="font-display font-bold text-base text-rose-500">Account Session</div>
          <p class="text-xs text-slate-500 dark:text-slate-400">Your profile, course selection, and Day ${state.streak.days} streak stay saved on this laptop when you log back in.</p>
        </div>
        <button id="btnProfileLogoutBottom" class="px-5 py-3 rounded-xl bg-rose-600 text-white font-display font-bold text-xs hover:bg-rose-500 transition shrink-0">
          Log Out of ITCrack AI
        </button>
      </section>
    `;

    document.getElementById('profBackDash').addEventListener('click', () => navigate('dashboard'));
    document.getElementById('btnProfileToggleMode').addEventListener('click', () => {
      profileEditMode = !profileEditMode;
      renderCurrentView();
    });
    document.getElementById('btnOpenPrivacyFromProfile').addEventListener('click', () => {
      document.getElementById('privacyModal').classList.remove('hidden');
    });

    if (profileEditMode) {
      document.getElementById('btnCancelProfEdit').addEventListener('click', () => {
        profileEditMode = false;
        renderCurrentView();
      });
      document.getElementById('profileEditForm').addEventListener('submit', (e) => {
        e.preventDefault();
        const fd = new FormData(e.target);
        const ageNum = Number(fd.get('age'));
        if (!Number.isFinite(ageNum) || ageNum < 15 || ageNum > 85) {
          alert('Please enter a valid student age between 15 and 85.');
          return;
        }
        state.profile.name = String(fd.get('name') || '').trim();
        state.domain = String(fd.get('domain') || state.domain);
        state.profile.age = String(ageNum);
        state.profile.gradYear = String(fd.get('gradYear') || '').trim();
        state.profile.course = String(fd.get('course') || '').trim();
        state.profile.college = String(fd.get('college') || '').trim();
        state.profile.phone = String(fd.get('phone') || '').trim();
        state.profile.location = String(fd.get('location') || '').trim();
        state.profile.careerGoal = String(fd.get('careerGoal') || '').trim();
        state.profile.skills = String(fd.get('skills') || '').trim();
        state.profile.privacyAccepted = Boolean(fd.get('privacyAccepted'));

        // Auto-tick first checklist item when complete
        if (isProfileComplete(state.profile)) {
          const profTask = state.checklist.find((c) => c.id === 'c1');
          if (profTask) profTask.done = true;
        }
        profileEditMode = false;
        persistUser();
        updateShellChrome();
        renderCurrentView();
      });
    } else {
      document.getElementById('btnInlineEditProf').addEventListener('click', () => {
        profileEditMode = true;
        renderCurrentView();
      });
    }

    document.getElementById('btnProfileLogoutBottom').addEventListener('click', () => {
      setActiveEmail('');
      state = null;
      currentView = 'dashboard';
      profileEditMode = false;
      showAuthGate();
    });
  }

  function renderRound1(main) {
    const d = DOMAINS[state.domain];
    main.innerHTML = `
      <div class="flex items-center justify-between">
        <div>
          <h1 class="font-display font-bold text-2xl">Round 1: Communication &amp; Intro Pitch</h1>
          <p class="text-xs text-slate-500 dark:text-slate-400">Tailored for ${escapeHtml(d.label)}</p>
        </div>
        <button data-back="dashboard" class="px-3 py-2 rounded-xl text-xs font-semibold border border-slate-300 dark:border-slate-700">&larr; Dashboard</button>
      </div>
      <section class="glass-card space-y-4">
        <div class="font-display font-bold text-base">60-Second Self Introduction Builder</div>
        <div class="grid grid-cols-1 sm:grid-cols-3 gap-3 text-xs">
          <div class="p-3 rounded-xl bg-cyan-500/10 border border-cyan-500/30">
            <div class="font-bold text-cyan-500">1. Present (15s)</div>
            <p class="mt-1">Hi, I'm ${escapeHtml(state.profile.name)}, studying ${escapeHtml(state.profile.course || 'Computer Science')} at ${escapeHtml(state.profile.college || 'my college')}, focusing on ${escapeHtml(d.label)}.</p>
          </div>
          <div class="p-3 rounded-xl bg-indigo-500/10 border border-indigo-500/30">
            <div class="font-bold text-indigo-400">2. Proof (30s)</div>
            <p class="mt-1">Share 1 quantifiable project using ${escapeHtml(d.skills.slice(0, 2).join(' & '))} and a concrete latency, bug, or UX improvement.</p>
          </div>
          <div class="p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/30">
            <div class="font-bold text-emerald-500">3. Future (15s)</div>
            <p class="mt-1">Explain why this team's tech stack matches your goal: ${escapeHtml(state.profile.careerGoal)}.</p>
          </div>
        </div>
        <div class="pt-2">
          <label class="block text-xs font-bold mb-1">Draft Your Spoken Pitch &amp; Check Word Pace (~130 words = 60s)</label>
          <textarea id="pitchArea" rows="4" class="w-full p-3 rounded-xl text-sm bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" placeholder="Hi, I'm ${escapeHtml(state.profile.name)}..."></textarea>
          <div id="pitchCount" class="text-xs text-slate-400 mt-1">0 words (~0 sec)</div>
        </div>
      </section>
    `;
    main.querySelector('[data-back]').addEventListener('click', () => navigate('dashboard'));
    const area = document.getElementById('pitchArea');
    area.addEventListener('input', () => {
      const words = area.value.trim() ? area.value.trim().split(/\s+/).length : 0;
      const secs = Math.round((words / 130) * 60);
      document.getElementById('pitchCount').textContent = `${words} words (~${secs} sec)`;
    });
  }

  function renderRound2(main) {
    const q = APTITUDE_QUESTIONS[aptIndex % APTITUDE_QUESTIONS.length];
    main.innerHTML = `
      <div class="flex items-center justify-between">
        <div>
          <h1 class="font-display font-bold text-2xl">Round 2: Quantitative Aptitude Sprint</h1>
          <p class="text-xs text-slate-500 dark:text-slate-400">Score: ${state.aptitudeCorrect} / ${state.aptitudeAttempted}</p>
        </div>
        <button data-back="dashboard" class="px-3 py-2 rounded-xl text-xs font-semibold border border-slate-300 dark:border-slate-700">&larr; Dashboard</button>
      </div>
      <section class="glass-card space-y-4">
        <div class="text-xs font-bold text-amber-500">QUESTION ${(aptIndex % APTITUDE_QUESTIONS.length) + 1} OF ${APTITUDE_QUESTIONS.length}</div>
        <div class="font-display font-bold text-lg">${escapeHtml(q.q)}</div>
        <div class="space-y-2">
          ${q.options
            .map((opt, idx) => {
              let cls = 'border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slateSurface';
              if (aptSelected !== null) {
                if (idx === q.answer) cls = 'border-emerald-500 bg-emerald-500/15 text-emerald-400';
                else if (idx === aptSelected) cls = 'border-rose-500 bg-rose-500/15 text-rose-400';
              }
              return `<button data-apt-opt="${idx}" class="w-full text-left p-3 rounded-xl border text-sm font-medium ${cls}">${escapeHtml(opt)}</button>`;
            })
            .join('')}
        </div>
        ${
          aptSelected !== null
            ? `<div class="p-3 rounded-xl bg-cyan-500/10 border border-cyan-500/30 text-xs">${escapeHtml(q.why)}</div>
               <button id="btnNextApt" class="px-4 py-2 rounded-xl bg-cyan-500 text-slate-950 font-bold text-xs">Next Question &rarr;</button>`
            : ''
        }
      </section>
    `;
    main.querySelector('[data-back]').addEventListener('click', () => navigate('dashboard'));
    main.querySelectorAll('[data-apt-opt]').forEach((btn) => {
      btn.addEventListener('click', () => {
        if (aptSelected !== null) return;
        aptSelected = Number(btn.dataset.aptOpt);
        state.aptitudeAttempted += 1;
        if (aptSelected === q.answer) state.aptitudeCorrect += 1;
        persistUser();
        updateShellChrome();
        renderCurrentView();
      });
    });
    const nextBtn = document.getElementById('btnNextApt');
    if (nextBtn) {
      nextBtn.addEventListener('click', () => {
        aptIndex += 1;
        aptSelected = null;
        renderCurrentView();
      });
    }
  }

  function renderRound3(main) {
    const d = DOMAINS[state.domain];
    main.innerHTML = `
      <div class="flex items-center justify-between">
        <div>
          <h1 class="font-display font-bold text-2xl">Round 3: ${escapeHtml(d.label)} Academy</h1>
          <p class="text-xs text-slate-500 dark:text-slate-400">Simple 4-sentence explainer, interactive flashcards &amp; real-world scenario</p>
        </div>
        <button data-back="dashboard" class="px-3 py-2 rounded-xl text-xs font-semibold border border-slate-300 dark:border-slate-700">&larr; Dashboard</button>
      </div>

      <section class="glass-card space-y-2 border-l-4 border-l-indigo-500">
        <div class="text-xs font-bold text-indigo-400 uppercase">Explain Like I'm a Beginner</div>
        <p class="text-sm leading-relaxed text-slate-700 dark:text-slate-200">${escapeHtml(d.explainer)}</p>
      </section>

      <section class="space-y-2">
        <div class="font-display font-bold text-base">Tap Any Flashcard to Flip Answer</div>
        <div class="grid grid-cols-1 sm:grid-cols-2 gap-3">
          ${d.flashcards
            .map((c, idx) => {
              const flipped = flippedCardIndex === idx;
              return `<button data-card-idx="${idx}" class="flashcard-inner glass-card text-left min-h-[115px] flex flex-col justify-between ${
                flipped ? 'border-cyan-400 bg-cyan-500/10' : ''
              }">
                <div class="text-[11px] font-bold uppercase ${flipped ? 'text-cyan-400' : 'text-slate-400'}">${flipped ? 'ANSWER' : 'CONCEPT'}</div>
                <div class="text-sm font-semibold mt-1">${escapeHtml(flipped ? c.a : c.q)}</div>
              </button>`;
            })
            .join('')}
        </div>
      </section>

      <section class="glass-card space-y-3">
        <div class="text-xs font-bold text-amber-500">REAL-WORLD SCENARIO QUIZ</div>
        <div class="font-display font-bold text-base">${escapeHtml(d.quiz.q)}</div>
        <div class="space-y-2">
          ${d.quiz.options
            .map((opt, idx) => {
              let cls = 'border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slateSurface';
              if (domainQuizSelected !== null) {
                if (idx === d.quiz.answer) cls = 'border-emerald-500 bg-emerald-500/15 text-emerald-400';
                else if (idx === domainQuizSelected) cls = 'border-rose-500 bg-rose-500/15 text-rose-400';
              }
              return `<button data-dq-opt="${idx}" class="w-full text-left p-3 rounded-xl border text-xs font-semibold ${cls}">${escapeHtml(opt)}</button>`;
            })
            .join('')}
        </div>
        ${domainQuizSelected !== null ? `<div class="p-3 rounded-xl bg-emerald-500/10 text-xs">${escapeHtml(d.quiz.why)}</div>` : ''}
      </section>
    `;
    main.querySelector('[data-back]').addEventListener('click', () => navigate('dashboard'));
    main.querySelectorAll('[data-card-idx]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const idx = Number(btn.dataset.cardIdx);
        flippedCardIndex = flippedCardIndex === idx ? null : idx;
        renderCurrentView();
      });
    });
    main.querySelectorAll('[data-dq-opt]').forEach((btn) => {
      btn.addEventListener('click', () => {
        domainQuizSelected = Number(btn.dataset.dqOpt);
        renderCurrentView();
      });
    });
  }

  function renderRound4(main) {
    const d = DOMAINS[state.domain];
    main.innerHTML = `
      <div class="flex items-center justify-between">
        <div>
          <h1 class="font-display font-bold text-2xl">Round 4: Coding &amp; SQL Sandbox</h1>
          <p class="text-xs text-slate-500 dark:text-slate-400">${escapeHtml(d.coding.title)}</p>
        </div>
        <button data-back="dashboard" class="px-3 py-2 rounded-xl text-xs font-semibold border border-slate-300 dark:border-slate-700">&larr; Dashboard</button>
      </div>
      <section class="glass-card space-y-3">
        <p class="text-sm text-slate-600 dark:text-slate-300">${escapeHtml(d.coding.prompt)}</p>
        <textarea id="codeEditorBox" rows="10" class="w-full p-3 rounded-xl font-mono text-xs bg-slate-950 text-cyan-200 border border-slate-700 focus:outline-none">${escapeHtml(d.coding.starter)}</textarea>
        <div class="flex flex-wrap items-center justify-between gap-2">
          <span class="text-xs font-mono text-emerald-400">${escapeHtml(d.coding.complexity)}</span>
          <button id="btnAskCodeReview" class="px-4 py-2 rounded-xl bg-indigo-600 text-white text-xs font-bold hover:bg-indigo-500">Ask AI Tutor to Review Code</button>
        </div>
      </section>
    `;
    main.querySelector('[data-back]').addEventListener('click', () => navigate('dashboard'));
    document.getElementById('btnAskCodeReview').addEventListener('click', () => {
      const code = document.getElementById('codeEditorBox').value;
      askTutor(`Review my ${d.shortLabel} solution for bugs and Big-O complexity:\n${code.slice(0, 600)}`);
    });
  }

  function renderRound5(main) {
    const d = DOMAINS[state.domain];
    main.innerHTML = `
      <div class="flex items-center justify-between">
        <div>
          <h1 class="font-display font-bold text-2xl">Round 5: AI Mock Interview &amp; Resume</h1>
          <p class="text-xs text-slate-500 dark:text-slate-400">${escapeHtml(d.label)} Scorecard Tracker</p>
        </div>
        <button data-back="dashboard" class="px-3 py-2 rounded-xl text-xs font-semibold border border-slate-300 dark:border-slate-700">&larr; Dashboard</button>
      </div>

      <section class="glass-card space-y-3">
        <div class="font-display font-bold text-base">${escapeHtml(d.resume.title)}</div>
        <ul class="space-y-1.5 text-xs text-slate-600 dark:text-slate-300 list-disc pl-4">
          ${d.resume.bullets.map((b) => `<li>${escapeHtml(b)}</li>`).join('')}
        </ul>
      </section>

      <section class="glass-card space-y-3">
        <div class="font-display font-bold text-base">Log Mock Interview Scorecard</div>
        <form id="scorecardForm" class="grid grid-cols-1 sm:grid-cols-3 gap-3 text-xs">
          <div>
            <label class="block font-bold mb-1">Technical (1–10)</label>
            <input name="tech" type="number" min="1" max="10" value="8" class="w-full px-3 py-2 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
          </div>
          <div>
            <label class="block font-bold mb-1">Communication (1–10)</label>
            <input name="comm" type="number" min="1" max="10" value="8" class="w-full px-3 py-2 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
          </div>
          <div>
            <label class="block font-bold mb-1">Confidence (1–10)</label>
            <input name="conf" type="number" min="1" max="10" value="9" class="w-full px-3 py-2 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
          </div>
          <div class="sm:col-span-3 flex gap-2">
            <input name="note" required placeholder="Key feedback takeaway (e.g., explain edge cases before coding)" class="flex-1 px-3 py-2 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
            <button type="submit" class="px-4 py-2 rounded-xl bg-cyan-500 text-slate-950 font-bold">Save Scorecard</button>
          </div>
        </form>
        <div class="space-y-2 pt-2">
          ${
            state.scorecards.length
              ? state.scorecards
                  .slice()
                  .reverse()
                  .map(
                    (s) => `<div class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface flex items-center justify-between text-xs">
                      <div><strong>${escapeHtml(s.domainLabel)}</strong> • ${escapeHtml(s.note)}</div>
                      <span class="font-bold text-cyan-400">Tech ${s.tech} | Comm ${s.comm} | Conf ${s.conf}</span>
                    </div>`
                  )
                  .join('')
              : '<p class="text-xs text-slate-400">No scorecards saved yet. Log your first mock interview above.</p>'
          }
        </div>
      </section>
    `;
    main.querySelector('[data-back]').addEventListener('click', () => navigate('dashboard'));
    document.getElementById('scorecardForm').addEventListener('submit', (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      state.scorecards.push({
        domainLabel: d.shortLabel,
        tech: Number(fd.get('tech')) || 8,
        comm: Number(fd.get('comm')) || 8,
        conf: Number(fd.get('conf')) || 8,
        note: String(fd.get('note') || '').trim(),
        date: todayKey()
      });
      persistUser();
      updateShellChrome();
      renderCurrentView();
    });
  }

  function renderPeerBoard(main) {
    const mins = String(Math.floor(peerTimerSec / 60)).padStart(2, '0');
    const secs = String(peerTimerSec % 60).padStart(2, '0');

    main.innerHTML = `
      <div class="flex items-center justify-between">
        <div>
          <h1 class="font-display font-bold text-2xl">Peer Mock Calendar &amp; Prompt Timer</h1>
          <p class="text-xs text-slate-500 dark:text-slate-400">Schedule peer interviews and run timed prompt drills</p>
        </div>
        <button data-back="dashboard" class="px-3 py-2 rounded-xl text-xs font-semibold border border-slate-300 dark:border-slate-700">&larr; Dashboard</button>
      </div>

      <section class="glass-card space-y-4">
        <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div>
            <div class="text-xs font-bold text-violet-400">RANDOMIZED PEER INTERVIEW PROMPT</div>
            <div class="font-display font-bold text-base mt-1" id="peerPromptText">${escapeHtml(currentPeerPrompt)}</div>
          </div>
          <div class="font-mono font-bold text-2xl text-cyan-400" id="peerClock">${mins}:${secs}</div>
        </div>
        <div class="flex flex-wrap gap-2">
          <button id="btnShufflePrompt" class="px-3 py-2 rounded-xl text-xs font-bold border border-slate-300 dark:border-slate-700">Shuffle Prompt</button>
          <button id="btnStartPeerTimer" class="px-4 py-2 rounded-xl text-xs font-bold bg-cyan-500 text-slate-950">${peerTimerId ? 'Pause Timer' : 'Start 2-Min Timer'}</button>
          <button id="btnResetPeerTimer" class="px-3 py-2 rounded-xl text-xs font-semibold border border-slate-300 dark:border-slate-700">Reset</button>
        </div>
      </section>

      <section class="glass-card space-y-3">
        <div class="font-display font-bold text-base">Schedule Peer Session</div>
        <form id="peerForm" class="grid grid-cols-1 sm:grid-cols-3 gap-2 text-xs">
          <input name="partner" required placeholder="Peer Name / Handle" class="px-3 py-2 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
          <input name="slot" required placeholder="e.g., Sat 6:00 PM IST" class="px-3 py-2 rounded-xl bg-slate-100 dark:bg-slateSurface border border-slate-200 dark:border-slate-700" />
          <button type="submit" class="px-4 py-2 rounded-xl bg-violet-500 text-white font-bold">Add to Calendar</button>
        </form>
        <div class="space-y-2">
          ${state.peerSessions
            .map(
              (s, idx) => `<div class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface flex items-center justify-between text-xs">
                <span><strong>${escapeHtml(s.partner)}</strong> — ${escapeHtml(s.slot)} (${escapeHtml(s.track)})</span>
                <button data-del-peer="${idx}" class="text-rose-400 font-bold">Remove</button>
              </div>`
            )
            .join('')}
        </div>
      </section>
    `;

    main.querySelector('[data-back]').addEventListener('click', () => navigate('dashboard'));
    document.getElementById('btnShufflePrompt').addEventListener('click', () => {
      currentPeerPrompt = PEER_PROMPTS[Math.floor(Math.random() * PEER_PROMPTS.length)];
      renderCurrentView();
    });
    document.getElementById('btnStartPeerTimer').addEventListener('click', () => {
      if (peerTimerId) {
        clearInterval(peerTimerId);
        peerTimerId = null;
        renderCurrentView();
      } else {
        peerTimerId = setInterval(() => {
          if (peerTimerSec > 0) peerTimerSec -= 1;
          else {
            clearInterval(peerTimerId);
            peerTimerId = null;
          }
          const clock = document.getElementById('peerClock');
          if (clock) {
            clock.textContent = `${String(Math.floor(peerTimerSec / 60)).padStart(2, '0')}:${String(peerTimerSec % 60).padStart(2, '0')}`;
          }
        }, 1000);
        renderCurrentView();
      }
    });
    document.getElementById('btnResetPeerTimer').addEventListener('click', () => {
      if (peerTimerId) clearInterval(peerTimerId);
      peerTimerId = null;
      peerTimerSec = 120;
      renderCurrentView();
    });
    document.getElementById('peerForm').addEventListener('submit', (e) => {
      e.preventDefault();
      const fd = new FormData(e.target);
      state.peerSessions.push({
        partner: String(fd.get('partner') || '').trim(),
        slot: String(fd.get('slot') || '').trim(),
        track: DOMAINS[state.domain].shortLabel
      });
      persistUser();
      updateShellChrome();
      renderCurrentView();
    });
    main.querySelectorAll('[data-del-peer]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.peerSessions.splice(Number(btn.dataset.delPeer), 1);
        persistUser();
        updateShellChrome();
        renderCurrentView();
      });
    });
  }

  function exportSummaryPdf() {
    if (!state) return;
    if (!window.jspdf || !window.jspdf.jsPDF) {
      alert('PDF library is still loading. Please try again in a moment.');
      return;
    }
    const { jsPDF } = window.jspdf;
    const doc = new jsPDF();
    const d = DOMAINS[state.domain];
    const p = state.profile;
    let y = 18;

    doc.setFontSize(18);
    doc.text('ITCrack AI — Student Career Readiness Report', 14, y);
    y += 9;
    doc.setFontSize(11);
    doc.text(`Student: ${p.name} (${p.email})`, 14, y);
    y += 6;
    doc.text(`Course: ${p.course || d.label} | College: ${p.college || 'Not specified'}`, 14, y);
    y += 6;
    doc.text(`Location: ${p.location || 'Not specified'} | Target Track: ${d.label}`, 14, y);
    y += 8;
    doc.text(`Readiness Score: ${computeReadinessScore()}% | Study Streak: Day ${state.streak.days} | Aptitude: ${state.aptitudeCorrect}/${state.aptitudeAttempted}`, 14, y);
    y += 10;

    doc.setFontSize(13);
    doc.text('Checklist Progress', 14, y);
    y += 6;
    doc.setFontSize(10);
    state.checklist.forEach((c) => {
      doc.text(`[${c.done ? 'x' : ' '}] ${c.text}`, 16, y);
      y += 6;
    });
    y += 4;

    doc.setFontSize(13);
    doc.text('Mock Interview Scorecards', 14, y);
    y += 6;
    doc.setFontSize(10);
    if (!state.scorecards.length) {
      doc.text('No mock interview scorecards logged yet.', 16, y);
    } else {
      state.scorecards.slice(-6).forEach((s) => {
        doc.text(`${s.date} (${s.domainLabel}) - Tech:${s.tech} Comm:${s.comm} Conf:${s.conf} | ${s.note}`, 16, y);
        y += 6;
      });
    }

    doc.save(`ITCrack_AI_Readiness_${p.name.replace(/\s+/g, '_')}.pdf`);
  }

  function getByok() {
    try {
      return JSON.parse(localStorage.getItem(BYOK_KEY) || '{}');
    } catch (_) {
      return {};
    }
  }

  function updateTutorModeLabel() {
    const cfg = getByok();
    const label = document.getElementById('tutorModeLabel');
    if (cfg.apiKey && cfg.provider && cfg.provider !== 'fallback') {
      label.textContent = `Live ${cfg.provider.toUpperCase()} Key Connected`;
    } else {
      label.textContent = 'Built-In Offline Fallback Ready';
    }
  }

  function renderTutorChips() {
    if (!state) return;
    const d = DOMAINS[state.domain];
    const chips = [
      `Explain ${d.shortLabel} simply`,
      `Top 3 ${d.shortLabel} interview questions`,
      'How to optimize SQL queries?'
    ];
    const container = document.getElementById('tutorQuickChips');
    container.innerHTML = chips
      .map(
        (c) => `<button type="button" class="px-2.5 py-1 rounded-full text-[11px] font-semibold bg-indigo-500/10 text-indigo-500 dark:text-indigo-300 border border-indigo-500/20 hover:bg-indigo-500/20">${escapeHtml(c)}</button>`
      )
      .join('');
    container.querySelectorAll('button').forEach((btn, i) => {
      btn.addEventListener('click', () => askTutor(chips[i]));
    });
  }

  async function askTutor(question) {
    if (!question.trim() || !state) return;
    const box = document.getElementById('tutorMessages');
    box.innerHTML += `<div class="p-3 rounded-xl bg-cyan-500/15 text-right text-xs font-medium">${escapeHtml(question)}</div>`;
    const pendingId = 'msg_' + Date.now();
    box.innerHTML += `<div id="${pendingId}" class="p-3 rounded-xl bg-slate-100 dark:bg-slateSurface text-xs text-slate-400">Thinking...</div>`;
    box.scrollTop = box.scrollHeight;

    const cfg = getByok();
    const d = DOMAINS[state.domain];
    let reply = '';

    try {
      if (cfg.apiKey && cfg.provider === 'gemini') {
        const res = await fetch(
          `https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=${encodeURIComponent(cfg.apiKey)}`,
          {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
              contents: [{ parts: [{ text: `You are ITCrack AI tutor for a ${d.label} student. Explain clearly in 3-5 sentences:\n${question}` }] }]
            })
          }
        );
        const json = await res.json();
        reply = json?.candidates?.[0]?.content?.parts?.[0]?.text || '';
      } else if (cfg.apiKey && cfg.provider === 'openai') {
        const res = await fetch('https://api.openai.com/v1/chat/completions', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${cfg.apiKey}` },
          body: JSON.stringify({
            model: 'gpt-4o-mini',
            messages: [
              { role: 'system', content: `You are ITCrack AI tutor for ${d.label}. Be concise and beginner friendly.` },
              { role: 'user', content: question }
            ]
          })
        });
        const json = await res.json();
        reply = json?.choices?.[0]?.message?.content || '';
      } else if (cfg.apiKey && cfg.provider === 'claude') {
        const res = await fetch('https://api.anthropic.com/v1/messages', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'x-api-key': cfg.apiKey,
            'anthropic-version': '2023-06-01',
            'anthropic-dangerous-direct-browser-access': 'true'
          },
          body: JSON.stringify({
            model: 'claude-3-5-haiku-latest',
            max_tokens: 350,
            messages: [{ role: 'user', content: `ITCrack AI tutor (${d.label}): ${question}` }]
          })
        });
        const json = await res.json();
        reply = json?.content?.[0]?.text || '';
      }
    } catch (_) {}

    if (!reply) {
      reply = `${d.explainer} Tip for "${question.slice(0, 50)}": break the problem into input constraints, core data structure/API contract, and edge-case tests. Focus on ${d.skills.slice(0, 3).join(', ')}.`;
    }

    const pendingEl = document.getElementById(pendingId);
    if (pendingEl) {
      pendingEl.className = 'p-3 rounded-xl bg-slate-100 dark:bg-slateSurface text-xs leading-relaxed';
      pendingEl.textContent = reply;
    }
    box.scrollTop = box.scrollHeight;
  }

  function wireStaticListeners() {
    // Auth Gate listeners
    document.getElementById('btnToggleAuthMode').addEventListener('click', () => {
      authMode = authMode === 'register' ? 'login' : 'register';
      renderAuthMode();
    });
    document.getElementById('btnAuthPrivacyLink').addEventListener('click', () => {
      document.getElementById('privacyModal').classList.remove('hidden');
    });
    document.getElementById('btnAuthSecurityBadge').addEventListener('click', () => {
      document.getElementById('privacyModal').classList.remove('hidden');
    });

    document.getElementById('authForm').addEventListener('submit', (e) => {
      e.preventDefault();
      const email = document.getElementById('authEmail').value.trim().toLowerCase();
      if (!email) return;

      if (authMode === 'register') {
        const name = document.getElementById('authName').value.trim();
        const domain = document.getElementById('authCourseSelect').value || 'frontend';
        if (!name) {
          alert('Please enter your Full Name to register.');
          return;
        }
        if (!document.getElementById('authPrivacyCheck').checked) {
          alert('Please agree to the Student Privacy & Security Policy to continue.');
          return;
        }
        const existing = accounts[email];
        if (existing) {
          state = existing;
          state.profile.name = name;
          state.domain = domain;
          setActiveEmail(email);
          persistUser();
          showAppShell(false, true);
        } else {
          state = createEmptyUserRecord(name, email, domain);
          setActiveEmail(email);
          persistUser();
          showAppShell(true, true);
        }
      } else {
        const existing = accounts[email];
        if (!existing) {
          alert('No student account found for that email on this laptop yet. Switch to Register to create your profile!');
          authMode = 'register';
          renderAuthMode();
          return;
        }
        state = existing;
        setActiveEmail(email);
        persistUser();
        showAppShell(false, true);
      }
    });

    // Header & Gmail-Style Drawer Toggle
    document.getElementById('btnDrawerToggle').addEventListener('click', () => {
      if (window.innerWidth < 1024) {
        const closed = document.getElementById('leftSidebar').classList.contains('-translate-x-full');
        if (closed) openMobileDrawer();
        else closeMobileDrawer();
      } else {
        sidebarCollapsedDesktop = !sidebarCollapsedDesktop;
        document.getElementById('leftSidebar').classList.toggle('sidebar-collapsed', sidebarCollapsedDesktop);
      }
    });
    document.getElementById('drawerBackdrop').addEventListener('click', closeMobileDrawer);

    document.getElementById('headerCourseBadge').addEventListener('click', () => navigate('round3'));
    document.getElementById('btnHeaderPdf').addEventListener('click', exportSummaryPdf);
    document.getElementById('btnHeaderTheme').addEventListener('click', () => {
      if (!state) return;
      state.theme = state.theme === 'dark' ? 'light' : 'dark';
      persistUser();
      applyTheme(state.theme);
    });
    document.getElementById('btnHeaderProfile').addEventListener('click', () => navigate('profile'));
    document.getElementById('btnDrawerProfileCard').addEventListener('click', () => navigate('profile'));

    document.querySelectorAll('[data-nav]').forEach((btn) => {
      btn.addEventListener('click', () => navigate(btn.dataset.nav));
    });

    document.getElementById('btnDrawerStreak').addEventListener('click', () => {
      if (window.innerWidth < 1024) closeMobileDrawer();
      syncStreakModalAndShow(false);
    });
    document.getElementById('btnDrawerPdf').addEventListener('click', () => {
      if (window.innerWidth < 1024) closeMobileDrawer();
      exportSummaryPdf();
    });
    document.getElementById('btnDrawerByok').addEventListener('click', () => {
      if (window.innerWidth < 1024) closeMobileDrawer();
      const cfg = getByok();
      document.getElementById('aiProviderSelect').value = cfg.provider || 'fallback';
      document.getElementById('aiKeyInput').value = cfg.apiKey || '';
      document.getElementById('byokModal').classList.remove('hidden');
    });
    document.getElementById('btnDrawerPrivacy').addEventListener('click', () => {
      if (window.innerWidth < 1024) closeMobileDrawer();
      document.getElementById('privacyModal').classList.remove('hidden');
    });

    // Streak Modal
    document.getElementById('btnStreakNotify').addEventListener('click', sendBrowserNotification);
    document.getElementById('btnStreakGoProfile').addEventListener('click', () => {
      document.getElementById('streakModal').classList.add('hidden');
      profileEditMode = true;
      navigate('profile');
    });
    document.getElementById('btnStreakContinue').addEventListener('click', () => {
      document.getElementById('streakModal').classList.add('hidden');
    });

    // Privacy Modal
    document.getElementById('btnClosePrivacy').addEventListener('click', () => {
      document.getElementById('privacyModal').classList.add('hidden');
    });
    document.getElementById('btnAckPrivacy').addEventListener('click', () => {
      document.getElementById('privacyModal').classList.add('hidden');
    });

    // BYOK Modal
    document.getElementById('btnCloseByok').addEventListener('click', () => {
      document.getElementById('byokModal').classList.add('hidden');
    });
    document.getElementById('btnClearByok').addEventListener('click', () => {
      localStorage.removeItem(BYOK_KEY);
      document.getElementById('aiKeyInput').value = '';
      document.getElementById('aiProviderSelect').value = 'fallback';
      updateTutorModeLabel();
      document.getElementById('byokModal').classList.add('hidden');
    });
    document.getElementById('btnSaveByok').addEventListener('click', () => {
      const provider = document.getElementById('aiProviderSelect').value;
      const apiKey = document.getElementById('aiKeyInput').value.trim();
      localStorage.setItem(BYOK_KEY, JSON.stringify({ provider, apiKey }));
      updateTutorModeLabel();
      document.getElementById('byokModal').classList.add('hidden');
    });

    // AI Tutor Form
    document.getElementById('tutorForm').addEventListener('submit', (e) => {
      e.preventDefault();
      const inp = document.getElementById('tutorInput');
      const q = inp.value.trim();
      if (!q) return;
      inp.value = '';
      askTutor(q);
    });
  }

  wireStaticListeners();
  if (state) {
    showAppShell(false, true);
  } else {
    showAuthGate();
  }
})();
