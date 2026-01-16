# Week 07 – Team 19 Meeting Agenda

## Meeting Information

| Item | Details |
| :--- | :--- |
| **Chair** | Munteanu, David-Ioan |
| **Agenda Creator** | Ozten, Mert Naci |
| **Minute taker** | van Delft, Bas |
| **Date** | 09-01-2026 |
| **Time** | 13:45 - 14:22 |
| **Location** | Physical |
| **Attendees** | De Castro González, Mateo<br>Naci Özten, Mert<br>Munteanu, David-Ioan<br>van Delft, Bas<br>Mitu, Dragos-Andrei<br>Ferrer, Jaume (Tentative - Flight Delayed)<br>Etezadi, Behdad |

---

## 1. Opening by Chair (1 minute)
* Welcome back from the break.
* **Urgent Logistics:** Note Jaume’s potential absence due to flight delays; he has notified the TA.

## 2. Approval of Agenda (1 minute)
* Check if anyone has urgent additions or changes.

## 3. Check-in: How is everyone doing? (2 minutes)
* Brief catch-up post-break to maintain a friendly team atmosphere.

## 4. Announcements by TA (5 minutes)

## 5. Review of Technical Summary Feedback (5 minutes)
* **Result:** Grade 9.3 (Excellent work!)
* **Discussion:** Review specific feedback to ensure the project stays on the "good path":
    * Removing `static{}` blocks and `.newClient()` in Server Utils (David’s finding).
    * Addressing the "excellent grade for unused services" comment (Jaume’s concern).

## 6. Presentation of Current App to TA (3 minutes)
* Showcase the most recent stable build.

## 7. Discussion Points

### 7.1 Critical Technical Change: The `Recipe_Ingredient` Entity (5 minutes)
* **Context:** Addresses the project issue regarding unit measurements (grams, kg, etc.).
* **Urgent Action:** Confirming everyone knows to **delete old database files** to prevent deserialization crashes (Jaume’s warning).
* **Impact:** Connection to Shopping List and Filtering features (Mateo’s point).

### 7.2 Merge Request (MR) Review & Pipeline Strategy (5 minutes)
* **Status Check:** Review the "cleanup" of approved MRs (Mateo/Jaume’s MRs).
* **Pipeline Strategy:** Discuss David’s request to keep the pipeline MR open longer for frontend testing vs. merging it now.

### 7.3 Week 7 Milestone Planning (5 minutes)
* **Goal:** Assign actionable tasks for the week.
* **Tasks:**
    * Automated requests (WebSocket refreshes).
    * Language translation.
    * Ingredient Database implementation (Bas/Jaume).

## 8. Closure (1 minute)
* Summarize key decisions.
* Confirm next meeting time.
