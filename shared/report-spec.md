# Dayglass Daily Report Specification (v1.0)

Both the native Android app (Kotlin) and the native iOS app (Swift) implement this identical scoring model, archetype classification, and JSON report schema.

## 1. Focus Score (0–100)

Start at `100.0`, then apply:

1. **Goal Adherence** (`-35` to `+5`):
   - `ratio = totalMinutes / dailyGoalMinutes`
   - If `ratio <= 0.80`: `+5.0`
   - If `0.80 < ratio <= 1.0`: `0.0`
   - If `ratio > 1.0`: `-min(35.0, (ratio - 1.0) * 45.0)`
2. **Category Balance** (`-15` to `0`):
   - Each category has a drain weight (`SOCIAL: 1.0`, `GAMES: 1.0`, `VIDEO: 0.9`, `OTHER: 0.5`, `MESSAGING: 0.45`, `UTILITIES: 0.15`, `READING: 0.1`, `PRODUCTIVITY: 0.0`).
   - `weightedDrainShare = sum(categoryMinutes * drainWeight) / max(1, totalMinutes)`
   - Penalty: `-min(15.0, weightedDrainShare * 18.0)`
3. **Pickup Fragmentation** (`-15` to `0`):
   - If `unlockCount > 35`: `-min(15.0, (unlockCount - 35) * 0.25)`
4. **Late-Night Screen Use** (`-10` to `0`):
   - Night minutes = usage in hours `23, 0, 1, 2, 3, 4`
   - `nightShare = nightMinutes / max(1, totalMinutes)`
   - Penalty: `-min(10.0, nightShare * 28.0)`

Clamp final value to integer `[0, 100]`.

## 2. Rhythm Archetype

Evaluated in order:
1. `NIGHT_OWL` — `nightShare >= 0.20` (at least 20% of usage during 10 PM–5 AM, including hour 22)
2. `DEEP_DIVER` — `totalMinutes >= 60` and `avgSessionMinutes >= 10.0` and `unlockCount <= 40`
3. `BUSY_SPARK` — `unlockCount >= 75`
4. `DRIFT_DAY` — `totalMinutes > dailyGoalMinutes * 1.25`
5. `DAWN_KEEPER` — `firstActiveMinuteOfDay >= 450` (7:30 AM) and `score >= 70`
6. `STEADY_FLOW` — `score >= 75`
7. `GENTLE_PAUSE` — fallback for moderate days

## 3. Daily Report JSON Schema

```json
{
  "date": "2026-12-22",
  "platform": "android | ios",
  "totalMinutes": 214,
  "dailyGoalMinutes": 240,
  "focusScore": 82,
  "archetype": "STEADY_FLOW",
  "unlockCount": 38,
  "sessionCount": 31,
  "longestBreakMinutes": 142,
  "firstActiveMinute": 494,
  "peakHour": 21,
  "deltaFromPreviousMinutes": -38,
  "streakDaysUnderGoal": 5,
  "hourlyMinutes": [0, 0, 0, 0, 0, 0, 0, 0, 12, 18, 14, 9, 22, 16, 11, 8, 14, 19, 15, 16, 20, 14, 6, 0],
  "categories": [],
  "topApps": [],
  "headline": "A calm, balanced day under your goal.",
  "narrative": "...",
  "tip": "..."
}
```
