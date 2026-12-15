---
stop: gap-buffer-editor
title: Gap buffer editor
class: GapBufferEditor
builds_on: stack
ideas: I-A0912
borrows:
status: draft
date: 2026-12-15
---

## The scene

The raffle draw is read on air from a script of 50,000 letters, and a volunteer edits it on a small screen while the producer calls out changes. The cursor starts in the middle of the script. Over the evening there are 20,000 changes: move the cursor a little left or right, type a word of up to ten letters, or delete up to ten letters before the cursor. Most changes land near the last one, because the producer works through a paragraph at a time. The screen also shows the ten letters before the cursor after each move, so the volunteer can see where they are.


## In hand

From Stack we have `StopStack`: a row of boxes touched only at one end, where a push puts a value on top and a pop takes the top one off, each in one step. We also know why it was good for Undo: the latest item is always the one on top.


## First try

Keep the script in one row of letters with a cursor number. To type, move every letter after the cursor along by the word's length and write the word in the gap. To delete, move every letter after the cursor back. To move the cursor, change the number.


## The wall

Typing one letter in the middle of 50,000 moves about 25,000 letters. Over the 20,000 changes the row moves 208,132,977 letters, almost all of them far from the cursor and none of them changed. Moving the cursor is cheap in the row, but the typing and deleting that the editor exists for are the expensive part.


## The turn

Every change happens at the cursor, so split the script there. Keep the letters left of the cursor on one stack, with the letter just before the cursor on top. Keep the letters right of the cursor on a second stack, with the letter just after the cursor on top. The cursor is the gap between the two tops.

Typing pushes letters on the left stack. Deleting pops them off it. Moving the cursor one place left pops a letter from the left stack and pushes it on the right one, and moving right does the reverse. Each letter typed, deleted or passed over costs one step, and no letter away from the cursor is ever touched. The ten letters before the cursor are the top ten of the left stack.

Putting the cursor in the middle at the start costs 25,000 moves, where the row needed one. After that the 20,000 changes cost 747,437 steps against 208,132,977, and both ways end with the same script of 49,515 letters.


## The tool

```java
public class GapBufferEditor {
    public static long steps;                            // letters written, moved or shifted

    // The first try: the script in one row with a cursor; typing or deleting in the middle shifts the rest.
    public static class Row {
        public char[] text = new char[200_000];
        public int length, cursor;
    }

    public static Row newRow() { return new Row(); }

    public static void type(Row r, String s) {
        for (int i = r.length - 1; i >= r.cursor; i--) { steps++; r.text[i + s.length()] = r.text[i]; }
        for (int i = 0; i < s.length(); i++) { steps++; r.text[r.cursor + i] = s.charAt(i); }
        r.cursor += s.length();
        r.length += s.length();
    }

    public static int delete(Row r, int k) {
        k = Math.min(k, r.cursor);
        for (int i = r.cursor; i < r.length; i++) { steps++; r.text[i - k] = r.text[i]; }
        r.cursor -= k;
        r.length -= k;
        return k;
    }

    public static void move(Row r, int by) {
        steps++;
        r.cursor = Math.max(0, Math.min(r.length, r.cursor + by));
    }

    // The turn: the text left of the cursor on one stack, the text right of it on another, nearest letter on top.
    public static class Editor {
        public int[] left = StopStack.newStack(200_000), right = StopStack.newStack(200_000);
    }

    public static Editor newEditor() { return new Editor(); }

    public static void type(Editor e, String s) {
        for (int i = 0; i < s.length(); i++) { steps++; StopStack.push(e.left, s.charAt(i)); }
    }

    public static int delete(Editor e, int k) {
        int done = 0;
        while (done < k && !StopStack.isEmpty(e.left)) { steps++; StopStack.pop(e.left); done++; }
        return done;
    }

    // Moving the cursor takes letters off the top of one stack and puts them on top of the other.
    public static void move(Editor e, int by) {
        for (; by < 0 && !StopStack.isEmpty(e.left); by++) { steps++; StopStack.push(e.right, StopStack.pop(e.left)); }
        for (; by > 0 && !StopStack.isEmpty(e.right); by--) { steps++; StopStack.push(e.left, StopStack.pop(e.right)); }
    }

    // Up to the last ten letters left of the cursor, as Design a Text Editor asks after each move.
    public static String lastTen(Editor e) {
        int n = Math.min(10, StopStack.size(e.left));
        StringBuilder b = new StringBuilder();
        for (int i = StopStack.size(e.left) - n + 1; i <= StopStack.size(e.left); i++) b.append((char) e.left[i]);
        return b.toString();
    }

    public static String text(Editor e) {
        StringBuilder b = new StringBuilder();
        for (int i = 1; i <= StopStack.size(e.left); i++) b.append((char) e.left[i]);
        for (int i = StopStack.size(e.right); i >= 1; i--) b.append((char) e.right[i]);
        return b.toString();
    }

    // The night's script: 50,000 letters from a fixed rule.
    public static String script(int n) {
        StringBuilder b = new StringBuilder();
        long x = 3;
        for (int i = 0; i < n; i++) { x = x * 48_271 % 2_147_483_647; b.append((char) ('a' + x % 26)); }
        return b.toString();
    }

    // ---- the checks (not part of the tool)
    public static void selfCheck() {
        Editor t = newEditor();
        type(t, "leetcode");
        assert delete(t, 4) == 4 && lastTen(t).equals("leet");
        type(t, "practice");
        move(t, -8);
        assert lastTen(t).equals("leet") && delete(t, 10) == 4;
        move(t, 6);
        assert lastTen(t).equals("practi") && text(t).equals("practice");

        String s = script(50_000);
        Row r = newRow();
        Editor e = newEditor();
        steps = 0; type(r, s); move(r, -25_000); long rowStart = steps;
        steps = 0; type(e, s); move(e, -25_000); long stackStart = steps;
        long rowEdits = 0, stackEdits = 0, x = 11;
        for (int k = 0; k < 20_000; k++) {
            x = x * 48_271 % 2_147_483_647;
            int op = (int) (x % 3), by = (int) (x / 3 % 401) - 200, len = (int) (x / 7 % 10) + 1;
            String w = s.substring(k, k + len);
            steps = 0;
            if (op == 0) move(r, by); else if (op == 1) type(r, w); else delete(r, len);
            rowEdits += steps;
            steps = 0;
            if (op == 0) move(e, by); else if (op == 1) type(e, w); else delete(e, len);
            stackEdits += steps;
        }
        String a = new String(r.text, 0, r.length), b = text(e);
        assert rowStart == 50_001 && stackStart == 75_000;
        assert rowEdits == 208_132_977L && stackEdits == 747_437 && a.length() == 49_515 && a.equals(b);
    }

    public static void main(String[] args) {
        selfCheck(); System.out.println("checks pass");
    }
}
```


## In pieces

| Piece | From | Method |
|---|---|---|
| The first try: one row and a cursor | new | `GapBufferEditor.newRow` |
| Type into the row, shifting the rest | new | `GapBufferEditor.type` |
| Delete from the row, shifting the rest back | new | `GapBufferEditor.delete` |
| The two stacks, split at the cursor | new | `GapBufferEditor.newEditor` |
| A stack of letters | stack | `StopStack.newStack` |
| Type: push on the left stack | stack | `StopStack.push` |
| Delete: pop from the left stack | stack | `StopStack.pop` |
| Move: pop from one, push on the other | new | `GapBufferEditor.move` |
| The ten letters before the cursor | new | `GapBufferEditor.lastTen` |
| The whole script, left stack then right | new | `GapBufferEditor.text` |
| The night's script | new | `GapBufferEditor.script` |


## What it costs

Typing or deleting k letters costs k steps, and moving the cursor k places costs k steps, wherever the cursor is in the script. The row's cost for typing and deleting is the number of letters after the cursor, about half the script each time. So the two stacks win when the cursor moves in small steps between edits, as it does here; a far jump of the cursor costs as many steps as the letters it passes. The memory is the same: each letter is in one stack or the other.


## Where it came from

Keeping the text of an editor in two parts with a gap at the cursor, so that edits at the cursor are cheap, is the gap buffer, used in early screen editors such as Emacs. [label: documented] [src: C. A. Finseth, The Craft of Text Editing: Emacs for the Modern World, Springer, 1991, chapter 6]

Seeing the two parts as two stacks that meet at the cursor is a common way to explain and build it, with no known first user. [label: folklore]


## Unlocked

- LC 2296 Design a Text Editor · anchor


## The hook

The last part of the show is a game. The presenter takes a ticket number, replaces it by the sum of the squares of its digits, and repeats: 19 becomes 82, then 68, then 100, then 1. A ticket that reaches 1 is a happy ticket and wins a bonus. But some tickets never reach 1 and go round forever. The presenter cannot keep a list of every number seen. Is there a way to tell that the numbers have started going round, keeping only two of them?
