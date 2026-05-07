# 🛡️ TrustPay AI
### *Smarter Banking Decisions — Responsible AI for Financial Safety*

> A full-stack enterprise-style Java Spring Boot application simulating AI-powered banking fraud detection, transaction intelligence, and explainable AI workflows.

---

## 🎯 What Is TrustPay AI?

TrustPay AI is a **lightweight enterprise AI banking platform** that simulates modern financial-services AI workflows. It combines:

- ✅ **Deterministic Rule Engine** — 8 configurable fraud rules
- ✅ **Behavior-Aware Anomaly Detection** — Z-score statistical deviation analysis
- ✅ **Explainable AI Insights** — Human-readable fraud justifications
- ✅ **Human-in-the-Loop Workflows** — Approve / Review / Reject alerts
- ✅ **Immutable Audit Logging** — Full transparency trail
- ✅ **Risk Score + AI Confidence** — Weighted composite scoring

---

## 🏗️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| MVC | Spring MVC + Thymeleaf |
| Database | H2 In-Memory (embedded) |
| Build | Maven |
| UI | Bootstrap 5 + Chart.js + Custom Dark CSS |
| IDE | IntelliJ IDEA |

---

## 🚀 How to Run

### Option A — Double-click `start.bat` (Windows)
```
Double-click start.bat in the project root
```

### Option B — IntelliJ IDEA
```
1. Open project in IntelliJ IDEA
2. Right-click TrustPayAiApplication.java → Run
```

### Option C — Maven CLI
```bash
# Set JAVA_HOME to JDK 17 first
set JAVA_HOME=C:\Program Files\Java\jdk-17
"C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2\plugins\maven\lib\maven3\bin\mvn.cmd" spring-boot:run
```

### Access the app:
| Page | URL |
|---|---|
| 📊 Dashboard | http://localhost:8080/dashboard |
| 🔍 Analyze Transaction | http://localhost:8080/transactions/analyze |
| 💳 All Transactions | http://localhost:8080/transactions |
| 🚨 Fraud Alerts | http://localhost:8080/alerts |
| 👥 Accounts | http://localhost:8080/accounts |
| 📋 Audit Logs | http://localhost:8080/audit |
| 🗄️ H2 Database | http://localhost:8080/h2-console |

> **H2 Console:** JDBC URL = `jdbc:h2:mem:trustpaydb` | User: `sa` | Password: *(empty)*

---

## 🤖 AI Agent Workflow

```
Transaction Submitted
        ↓
  TransactionAgent        ← Validates input, auto-derives customer context
        ↓
  RuleEngineAgent         ← Evaluates 8 deterministic fraud rules
        ↓
  BehaviorAnalysisAgent   ← Z-score deviation vs 30-day baseline
        ↓
  FraudInsightAgent       ← Composite risk score (Rule 50% + Anomaly 35% + Context 15%)
        ↓
  TrustVerificationAgent  ← Generates AI confidence score + explanation
        ↓
  ApprovalAgent           ← Routes to human review queue if score ≥ 40
        ↓
  AuditAgent              ← Immutable audit log entry
        ↓
  Final Banking Decision  ← APPROVED / FLAGGED / BLOCKED
```

---

## ⚡ Fraud Detection Rules

| Rule | Trigger | Weight |
|---|---|---|
| `LARGE_AMOUNT` | Amount > $10,000 | +15–25 |
| `HIGH_VELOCITY` | >10 transactions/hour | +10–25 |
| `UNUSUAL_HOURS` | 12AM–4AM | +15 |
| `ROUND_NUMBER_STRUCTURING` | Round amounts ≥ $5,000 | +10 |
| `RAPID_SEQUENTIAL_TRANSACTIONS` | ≥3 txns in 5 minutes | +20 |
| `HIGH_RISK_COUNTRY` | Nigeria, Cambodia, Romania, etc. | +25 |
| `INTERNATIONAL_TRANSACTION` | Non-home-country transaction | +8 |
| `HIGH_RISK_MERCHANT_CATEGORY` | Crypto, Gambling, Forex, Wire | +20 |
| `UNKNOWN_DEVICE` | Device ID starts with `UNKNOWN-` | +12 |

**Auto-block threshold: Risk Score ≥ 85**

---

## 📊 Risk Scoring Formula

```
Final Risk Score =
  (Rule Engine Score  × 0.50)
+ (Anomaly Score      × 0.35)
+ (Contextual Score   × 0.15)

Risk Levels:
  < 40  → LOW
  40–74 → MEDIUM
  75–84 → HIGH
  ≥ 85  → CRITICAL (Auto-blocked)

AI Confidence = base(0.85) + rule_bonus + anomaly_bonus ± adjustments
```

---

## 🗂️ Project Structure

```
src/main/java/com/trustpay/
├── TrustPayAiApplication.java
├── config/
│   └── DataInitializer.java          ← Seeds 25 customers, 50 transactions
├── controller/
│   ├── DashboardController.java
│   ├── TransactionController.java    ← AI analysis form submission
│   ├── FraudAlertController.java     ← Human approval workflow
│   ├── AccountController.java
│   ├── AuditController.java
│   └── AnalyticsController.java      ← REST JSON for Chart.js
├── service/
│   ├── FraudDetectionService.java    ← Main AI orchestrator
│   ├── RuleEngineService.java        ← 8 fraud rules
│   ├── AnomalyAnalysisService.java   ← Behavioral deviation
│   ├── RiskScoreService.java         ← Composite scoring
│   ├── AiExplanationService.java     ← Natural language explanations
│   ├── TransactionService.java
│   ├── AccountService.java
│   ├── DashboardService.java
│   └── AuditService.java
├── model/                            ← 5 JPA entities
├── repository/                       ← 5 Spring Data repos
├── dto/                              ← DashboardStatsDTO, TransactionDTO, FraudAlertDTO
└── enums/                            ← AccountType, TransactionType, RiskLevel, etc.

src/main/resources/
├── application.properties
├── templates/
│   ├── layout/base.html              ← Dark sidebar shell
│   ├── dashboard.html
│   ├── transactions.html
│   ├── transaction-detail.html       ← Full AI explanation + workflow steps
│   ├── analyze.html                  ← Submit new transaction
│   ├── fraud-alerts.html             ← Human-in-the-loop approval
│   ├── audit-logs.html
│   └── accounts.html
└── static/
    ├── css/trustpay.css              ← Dark enterprise glassmorphism theme
    └── js/trustpay.js                ← Chart.js defaults, animations
```

---

## 🌍 Deploy to Render (Free)

1. Push to GitHub
2. Create new **Web Service** on [render.com](https://render.com)
3. Connect your repo — `render.yaml` is already configured
4. Build: `./mvnw clean package -DskipTests`
5. Start: `java -jar target/trustpay-ai-1.0.0.jar`

---

## 💬 Interview Talking Points

### "Why this project?"
> It demonstrates enterprise AI concepts — rule engines, behavioral analytics, explainability, and human-in-the-loop workflows — without needing heavy ML frameworks. It's a realistic simulation of how modern banks build fraud detection.

### "How is AI used?"
> No black-box ML. The AI is **simulated but explainable**: a Rule Engine scores fraud indicators deterministically, a Behavior Analysis Engine computes statistical deviation from historical patterns, and an Explanation Engine generates human-readable justifications — exactly how enterprise explainable AI works.

### "How is confidence calculated?"
> `confidence = base(0.85) + (rulesTriggered × 0.02) + anomalyBonus`. More corroborating signals = higher confidence. Single weak rule with low risk = confidence penalty. Never random.

### "Rule Engine vs Behavioral AI?"
> Rule Engine = deterministic, fast, auditable (e.g., "amount > $10,000"). Behavioral AI = statistical, adaptive (e.g., "this amount is 4 standard deviations above average for this customer"). Together they model a defense-in-depth fraud detection architecture.

### "Responsible AI?"
> All AI decisions go through a **Human-in-the-Loop** approval queue. No transaction is automatically approved or blocked based solely on AI — a banking officer must confirm. This simulates real-world responsible AI governance frameworks.

---

## 🔮 Future Scope

- [ ] Spring Security authentication
- [ ] Real ML model integration (ONNX / Smile)
- [ ] WebSocket live transaction streaming
- [ ] Email/SMS alert notifications
- [ ] Customer risk profile evolution over time
- [ ] Export audit reports as PDF
- [ ] Multi-currency support

---

*Built with ❤️ — TrustPay AI · Java 17 · Spring Boot 3.2.5*
