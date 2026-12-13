# SpellBee — App Overview & User Guide

**SpellBee** is a kid-friendly native Android spelling practice app built with Kotlin and Jetpack Compose. Kids practice weekly spelling lists through spoken audio quizzes, earn golden stars for mastering words, and unlock collectible digital stickers to decorate their own customizable reward board. Everything is saved **locally on the device**—no account or internet connection required.

---

## Key Features

- **Kids Practice Mode** — Speaks each word aloud using Android's built-in Text-to-Speech, with buttons to repeat the word, hear it in an example sentence, and switch between Normal and Slow voice speeds.
- **Encouraging Feedback & Automatic Review** — Celebrates correct answers with streaks and positive messages, shows a letter-by-letter comparison for missed words, and automatically re-quizzes missed words in a **Bonus Review Round** at the end of the list.
- **Star Tracking per List** — Awards 1 to 3 golden stars per completed session based on first-try accuracy and tracks both the best star rating and total stars earned on each list.
- **Sticker Rewards & Customizable Board** — Kids unlock 12 digital stickers as their total stars grow, then design their own reward board with 4 scenic backdrops (*Meadow*, *Space*, *Clouds*, and *Ocean*) by placing, dragging, resizing, and tilting stickers.
- **PIN-Protected Parent Mode** — Lets parents create, paste, edit, and organize weekly spelling lists with optional example sentences behind a 4-digit PIN.

---

## Basic Instructions

### 1. Kid Home Screen

When you open **SpellBee**, the app starts in **Practice Mode** so children can begin practicing immediately.

![SpellBee Kid Home Screen](public/assets/aistudio/screenshot_1_317b16d2.png)

- **Top Bar:** Displays the child's **total stars** collected across all lists and the **Parent** lock button in the top-right corner.
- **My Sticker Board Card:** Shows how many stickers are unlocked out of 12 and opens the customizable reward board.
- **Weekly Spelling Lists:** Each card shows the list name, word count, best star rating (out of 3 stars), and a **Practice!** button. Two starter lists are pre-loaded so you can try the app right away.

---

### 2. Setting Up Parent Mode (PIN Protected)

1. Tap the **Parent** button in the top-right corner of the Home screen.
2. On your first visit, choose a **4-digit Parent PIN** and confirm it.

![Set a Parent PIN Dialog](public/assets/aistudio/screenshot_2_ed8ddcf4.png)

3. Once unlocked, **Parent Mode** displays all saved weekly spelling lists, word counts, and earned stars.

![Parent Mode Dashboard](public/assets/aistudio/screenshot_3_1c0e08c1.png)

#### Managing Weekly Spelling Lists
- **Create a New List:** Tap **+ New List** at the bottom right.
  1. Enter a **Weekly List Name** (e.g., *Week 3: Animal Friends*).
  2. In **Quick Add Words**, type or paste comma-separated or line-separated words and tap **Add Words to List**.
  3. Optionally add an **Example sentence** for any word so your child can hear it in context, and tap the speaker icon to preview pronunciation.
  4. Tap **Save List** to save it locally on the device.
- **Edit or Delete a List:** Tap the **pencil icon** on any list card to edit it, or the **trash icon** to delete it.
- **Change PIN:** Tap **Change PIN** in the top-right corner to update your 4-digit PIN anytime.
- **Return to Kids Mode:** Tap the back arrow in the top-left corner.

---

### 3. Practicing Spelling Words (Kids Mode)

Tap **Practice!** on any list card to start.

1. **Listen to the Word:** Each word is spoken aloud automatically.
   - Tap the blue speaker icon or **Repeat Word** to hear it again.
   - Tap **Hear in a Sentence** to hear the word in its example sentence.
   - Toggle **Normal / Slow** in the top-right corner for slower speech.
2. **Type & Check:** Enter the spelling in the large input box (autocorrect is disabled so answers aren't spoiled) and tap **Check Spelling!**

![Correct Answer Feedback](public/assets/aistudio/screenshot_4_9a8b6d6d.png)

3. **Encouraging Feedback & Automatic Re-Quiz:**
   - **Correct:** Celebrates the right answer and builds a streak. Tap **Next Word** to continue.
   - **Missed:** Shows what the child typed alongside color-coded letter tiles for the correct spelling and automatically adds the word to a **Bonus Review Round** at the end of the list.

![Missed Word Letter Comparison Feedback](public/assets/aistudio/screenshot_6_9138696b.png)

---

### 4. Earning Stars & Unlocking Stickers

When every word in the list has been mastered, the **Spelling Star!** summary screen appears:

![Practice Summary and Newly Unlocked Stickers](public/assets/aistudio/screenshot_7_52936528.png)

- **3 Stars:** 90%–100% first-try accuracy
- **2 Stars:** 65%–89% first-try accuracy
- **1 Star:** Completing and mastering every word in the list
- Any newly unlocked stickers are highlighted right on the summary screen with a shortcut to **Decorate Sticker Board!**.

---

### 5. Customizing the Sticker Reward Board

Open **My Sticker Board** from the Home screen or the Practice Summary screen.

![My Sticker Board and Sticker Book](public/assets/aistudio/screenshot_8_febe62ff.png)

- **Choose a Backdrop:** Switch between **Meadow**, **Space**, **Clouds**, and **Ocean**.
- **Place Stickers:** Tap any unlocked sticker in the **Sticker Book** tray to add it to the board.
- **Arrange & Customize:** Drag stickers anywhere on the board, or tap a placed sticker to resize (`-` / `+`), tilt left/right, or remove it.
- **Clear Board:** Use the sweep icon in the top-right corner to reset the canvas (unlocked stickers always stay unlocked).

#### Sticker Unlock Milestones

| Stars Needed | Sticker | Stars Needed | Sticker |
| :---: | :--- | :---: | :--- |
| 1 ★ | Happy Bee | 12 ★ | Ringed Planet |
| 2 ★ | Shooting Star | 15 ★ | Super Dino |
| 3 ★ | Sunny Rainbow | 18 ★ | Magic Wand |
| 5 ★ | Space Rocket | 21 ★ | Flutter Wing |
| 7 ★ | Spelling Crown | 25 ★ | Champion Cup |
| 9 ★ | Sweet Cupcake | 30 ★ | Mega Bolt |

---

## Privacy & Local Storage

All spelling lists, sentences, star counts, Parent PIN, and Sticker Board designs are stored locally on the device. No account sign-in or cloud upload is required.
